package com.example.spring_boot.controller;


import com.example.spring_boot.dto.BorrowRequest;
import com.example.spring_boot.dto.CreateBookRequest;
import com.example.spring_boot.model.Book;
import com.example.spring_boot.repo.BookRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookRepository repo;

    public BookController(BookRepository repo) {
        this.repo = repo;
    }

    // GET /api/books
    @GetMapping
    public List<Book> all() {
        return repo.findAll();
    }

    // GET /api/books/{isbn}
    @GetMapping("/{isbn}")
    public ResponseEntity<Book> byIsbn(@PathVariable String isbn) {
        return repo.findByIsbn(isbn)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/books
    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateBookRequest req) {
        if (req == null || req.isbn == null || req.title == null || req.author == null) {
            return ResponseEntity.badRequest().body("isbn/title/author required");
        }
        repo.add(new Book(req.isbn, req.title, req.author, false, null));
        return ResponseEntity.ok().body("created (or already exists)");
    }

    // DELETE /api/books/{isbn}
    @DeleteMapping("/{isbn}")
    public ResponseEntity<String> delete(@PathVariable String isbn) {
        int deleted = repo.deleteByIsbn(isbn);

        if (deleted == 0) {
            return ResponseEntity.status(404).body("not found");
        }

        return ResponseEntity.ok("deleted");
    }


    // PUT /api/books/{isbn}/borrow
    @PutMapping("/{isbn}/borrow")
    public ResponseEntity<?> borrow(@PathVariable String isbn, @RequestBody BorrowRequest req) {
        int updated = repo.borrow(isbn, req.userId);
        if (updated == 1) return ResponseEntity.ok("borrowed");
        return ResponseEntity.badRequest().body("not borrowed (already borrowed or isbn not found)");
    }

    // PUT /api/books/{isbn}/return
    @PutMapping("/{isbn}/return")

    public ResponseEntity<?> ret(@PathVariable String isbn) {
        int updated = repo.returnBook(isbn);

        if (updated == 0) {
            return new ResponseEntity<>("not found", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok("returned");
    }


    // PATCH /api/books/{isbn}/borrowed?value=true
    @PatchMapping("/{isbn}/borrowed")
    public ResponseEntity<?> setBorrowed(@PathVariable String isbn, @RequestParam boolean value) {
        int updated = repo.setBorrowedFlag(isbn, value);
        if (updated == 0)
            return new ResponseEntity<>("not found", HttpStatus.NOT_FOUND);
        return ResponseEntity.ok("updated");
    }
}
