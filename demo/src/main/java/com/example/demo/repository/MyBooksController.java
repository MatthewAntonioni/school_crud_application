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
@RequestMapping("/api/mybooks")
public class MyBooksController {

    private final JdbcTemplate jdbc;

    public MyBooksController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }


    @GetMapping("/{memberId}/loans")
    public List<Map<String, Object>> loans(@PathVariable String memberId) {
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

    // my waitlist (newest first)
    @GetMapping("/{memberId}/waitlist")
    public List<Map<String, Object>> waitlist(@PathVariable String memberId) {
        return jdbc.queryForList(
                "select r.ID as id, b.Title as title, r.Status as status "
                        + "from reservation r join book b on b.ID = r.B_ID "
                        + "where r.M_ID = ? "
                        + "order by r.ID desc",
                memberId);
    }

    // stop waiting for a book (only if its still pending or approved)
    @PostMapping("/{memberId}/waitlist/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable String memberId, @PathVariable int id) {
        int changed = jdbc.update(
                "update reservation set Status = 'cancelled' "
                        + "where ID = ? and M_ID = ? and Status in ('pending', 'approved')",
                id, memberId);
        if (changed == 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Can't cancel that one"));
        }
        return ResponseEntity.ok(Map.of("message", "Removed from the waitlist"));
    }
}