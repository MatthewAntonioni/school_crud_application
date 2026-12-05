package com.example.demo;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// backend for the member "my books" page (only reads, doesnt change anything)
//   GET /api/mybooks/{memberId}/loans      my books (out + returned)
//   GET /api/mybooks/{memberId}/waitlist   books im waiting for
@RestController
@RequestMapping("/api/mybooks")
public class MyBooksController {

    // jdbc lets us run sql on the library db
    private final JdbcTemplate jdbc;

    public MyBooksController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // my books, the ones still out first, then the returned ones
    // daysLeft = days until its due (negative = late), returned = null if still out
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

    // books im waiting for (newest first)
    @GetMapping("/{memberId}/waitlist")
    public List<Map<String, Object>> waitlist(@PathVariable String memberId) {
        return jdbc.queryForList(
                "select r.ID as id, b.Title as title, "
                        + "date_format(r.Date_reserved, '%Y-%m-%d') as dateReserved "
                        + "from reservation r join book b on b.ID = r.B_ID "
                        + "where r.M_ID = ? "
                        + "order by r.ID desc",
                memberId);
    }
}