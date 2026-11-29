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

// book suggestions: members suggest books, staff approve or deny them
//   GET  /api/requests               all suggestions waiting
//   POST /api/requests               member suggests a book
//   POST /api/requests/{id}/approve  staff approve (book gets added)
//   POST /api/requests/{id}/deny     staff deny (suggestion gets deleted)
//   GET  /api/publishers             list for the publisher dropdown
//   GET  /api/genres                 list for the genre dropdown
@RestController
@RequestMapping("/api")
public class BookRequest {

    // jdbc lets us run sql on the library db
    private final JdbcTemplate jdbc;

    public BookRequest(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // what the frontend sends us
    public record Suggest(String memberId, String title, String genre) {
    }

    public record Approve(Integer publisherId, Integer copies) {
    }

    // all suggestions, oldest first
    // also shows who suggested it and if we already have a book with that title
    @GetMapping("/requests")
    public List<Map<String, Object>> allRequests() {
        return jdbc.queryForList(
                "select r.ID as id, r.Title as title, r.Genre as genre, date_format(r.Date_requested, '%Y-%m-%d') as date, "
                        + "lpad(m.ID, 7, '0') as memberId, m.Name as memberName, "
                        + "(select count(*) from book b where b.Title = r.Title) as alreadyHave "
                        + "from book_request r join member m on m.ID = r.M_ID "
                        + "order by r.Date_requested, r.ID");
    }

    // member suggests a book
    @PostMapping("/requests")
    public ResponseEntity<?> suggest(@RequestBody Suggest in) {
        if (in.title() == null || in.title().isBlank() || in.genre() == null || in.memberId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Enter a book title and genre"));
        }
        jdbc.update("insert into book_request (Title, Genre, M_ID) values (?, ?, ?)",
                in.title().trim(), in.genre(), in.memberId());
        return ResponseEntity.ok(Map.of("message", "Suggestion sent!"));
    }

    // staff approve a suggestion
    // if we already have that book, just add copies??, otherwise make a new book
    // then the suggestion gets deleted
    @PostMapping("/requests/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable int id, @RequestBody Approve in) {
        List<Map<String, Object>> found = jdbc.queryForList(
                "select Title, Genre from book_request where ID = ?", id);
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "That suggestion is gone already"));
        }
        String title = (String) found.get(0).get("Title");
        String genre = (String) found.get(0).get("Genre");
        int copies = (in.copies() == null || in.copies() < 1) ? 1 : in.copies();

        // already have it = more copies
        int updated = jdbc.update("update book set Copies = Copies + ? where Title = ?", copies, title);
        String message;
        if (updated > 0) {
            message = "We already had \"" + title + "\", added " + copies + " more cop" + (copies == 1 ? "y" : "ies");
        } else {
            if (in.publisherId() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Pick a publisher first"));
            }
            jdbc.update("insert into book (Title, Genre, P_ID, Copies) values (?, ?, ?, ?)",
                    title, genre, in.publisherId(), copies);
            message = "Added \"" + title + "\" to the library";
        }

        jdbc.update("delete from book_request where ID = ?", id);
        return ResponseEntity.ok(Map.of("message", message));
    }

    // staff deny a suggestion = just delete it
    @PostMapping("/requests/{id}/deny")
    public ResponseEntity<?> deny(@PathVariable int id) {
        jdbc.update("delete from book_request where ID = ?", id);
        return ResponseEntity.ok(Map.of("message", "Suggestion denied"));
    }

    // dropdown lists
    @GetMapping("/publishers")
    public List<Map<String, Object>> publishers() {
        return jdbc.queryForList("select ID as id, Name as name from publisher order by Name");
    }

    @GetMapping("/genres")
    public List<Map<String, Object>> genres() {
        return jdbc.queryForList("select Genre as genre from genre order by Genre");
    }
}