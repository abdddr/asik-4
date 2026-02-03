
package com.example.spring_boot.repo;


import com.example.spring_boot.model.Book;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BookRepository {

    private final JdbcTemplate jdbc;

    public BookRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Book> mapper = (rs, rowNum) -> new Book(
            rs.getString("isbn"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getBoolean("is_borrowed"),
            (Integer) rs.getObject("borrowed_by")
    );

    public void add(Book b) {
        String sql = """
                INSERT INTO books (isbn, title, author, is_borrowed, borrowed_by)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (isbn) DO NOTHING
                """;
        jdbc.update(sql, b.getIsbn(), b.getTitle(), b.getAuthor(), b.isBorrowed(), b.getBorrowedBy());
    }

    public List<Book> findAll() {
        return jdbc.query("SELECT * FROM books ORDER BY title", mapper);
    }

    public Optional<Book> findByIsbn(String isbn) {
        List<Book> res = jdbc.query("SELECT * FROM books WHERE isbn = ?", mapper, isbn);
        return res.isEmpty() ? Optional.empty() : Optional.of(res.get(0));
    }

    public int deleteByIsbn(String isbn) {
        return jdbc.update("DELETE FROM books WHERE isbn = ?", isbn);
    }

    public int setBorrowedFlag(String isbn, boolean borrowed) {
        return jdbc.update("UPDATE books SET is_borrowed = ? WHERE isbn = ?", borrowed, isbn);
    }

    // borrow only if not borrowed
    public int borrow(String isbn, int userId) {
        String sql = """
                UPDATE books
                SET is_borrowed = TRUE, borrowed_by = ?
                WHERE isbn = ? AND is_borrowed = FALSE
                """;
        return jdbc.update(sql, userId, isbn);
    }

    public int returnBook(String isbn) {
        String sql = """
                UPDATE books
                SET is_borrowed = FALSE, borrowed_by = NULL
                WHERE isbn = ?
                """;
        return jdbc.update(sql, isbn);
    }
}
