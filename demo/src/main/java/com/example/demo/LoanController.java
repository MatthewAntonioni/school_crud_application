package com.example.demo;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    // jdbc lets us run sql on the library db
    private final JdbcTemplate jdbc;

    public LoanController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // what the frontend sends us when fining (which staff is doing it)
    public record FineRequest(Integer staffId) {}

    // fined = 1 if this loan already has a fine
    @GetMapping("/out")
    public List<Map<String, Object>> booksOut() {
        return jdbc.queryForList(
                "select l.ID as id, b.Title as title, "
                        + "lpad(m.ID, 7, '0') as memberId, m.Name as memberName, "
                        + "date_format(l.Date_loaned, '%Y-%m-%d') as dateLoaned, "
                        + "date_format(l.Due_date, '%Y-%m-%d') as dueDate, "
                        + "greatest(datediff(curdate(), l.Due_date), 0) as daysLate, "
                        + "(select count(*) from fine f where f.L_ID = l.ID) as fined "
                        + "from loan l "
                        + "join book b on b.ID = l.B_ID "
                        + "join member m on m.ID = l.M_ID "
                        + "where l.Date_returned is null "
                        + "order by l.Due_date, l.ID");
    }

    // daysLeft = days until due (negative = late), returned = null if still out
    @GetMapping("/member/{memberId}")
    public List<Map<String, Object>> myLoans(@PathVariable String memberId) {
        return jdbc.queryForList(
                "select l.ID as id, b.Title as title, "
                        + "date_format(l.Date_loaned, '%Y-%m-%d') as dateLoaned, "
                        + "date_format(l.Due_date, '%Y-%m-%d') as dueDate, "
                        + "date_format(l.Date_returned, '%Y-%m-%d') as returned, "
                        + "datediff(l.Due_date, curdate()) as daysLeft "
                        + "from loan l join book b on b.ID = l.B_ID "
                        + "where l.M_ID = ? "
                        + "order by l.Date_returned is not null, l.Due_date desc, l.ID desc",
                memberId);
    }

    // book came back, put todays date as the return date
    @PostMapping("/{id}/return")
    public ResponseEntity<?> returnBook(@PathVariable int id) {
        int updated = jdbc.update(
                "update loan set Date_returned = curdate() where ID = ? and Date_returned is null", id);
        if (updated == 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "That book is already returned"));
        }
        return ResponseEntity.ok(Map.of("message", "Marked as returned"));
    }


    // only works if its late and doesnt have a fine yet
    @PostMapping("/{id}/fine")
    public ResponseEntity<?> fine(@PathVariable int id, @RequestBody FineRequest in) {
        if (in.staffId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Log in as staff first"));
        }
        int added = jdbc.update(
                "insert into fine (L_ID, S_ID, Amount, Days_overdue) "
                        + "select l.ID, ?, datediff(curdate(), l.Due_date) * 0.25, datediff(curdate(), l.Due_date) "
                        + "from loan l "
                        + "where l.ID = ? and l.Due_date < curdate() "
                        + "and not exists (select 1 from fine f where f.L_ID = l.ID)",
                in.staffId(), id);
        if (added == 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "That book isn't late, or it already has a fine"));
        }

        // tell staff how much it was
        Map<String, Object> f = jdbc.queryForMap(
                "select Amount as amount, Days_overdue as days from fine where L_ID = ?", id);
        return ResponseEntity.ok(Map.of("message",
                "Fined $" + f.get("amount") + " for " + f.get("days") + " days late"));
    }
}