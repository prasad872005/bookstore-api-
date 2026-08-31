package com.bookstore.api.controller;

import com.bookstore.api.entity.Book;
import com.bookstore.api.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

private final BookService bookService;

public BookController(BookService bookService) {
    this.bookService = bookService;
}

// Get all books
@GetMapping
public ResponseEntity<List<Book>> getAllBooks() {
    return ResponseEntity.ok(bookService.getAllBooks());
}

// Get books with pagination
// Example: /api/books/paginated?page=0&size=10
@GetMapping("/paginated")
public ResponseEntity<Page<Book>> getBooks(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {

    Pageable pageable = PageRequest.of(page, size);

    return ResponseEntity.ok(bookService.getBooks(pageable));
}

// Search books by title
// Example: /api/books/search/title?title=java
@GetMapping("/search/title")
public ResponseEntity<Page<Book>> searchByTitle(
        @RequestParam String title,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {

    Pageable pageable = PageRequest.of(page, size);

    return ResponseEntity.ok(
            bookService.searchByTitle(title, pageable)
    );
}

// Search books by author
// Example: /api/books/search/author?author=martin
@GetMapping("/search/author")
public ResponseEntity<Page<Book>> searchByAuthor(
        @RequestParam String author,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {

    Pageable pageable = PageRequest.of(page, size);

    return ResponseEntity.ok(
            bookService.searchByAuthor(author, pageable)
    );
}

// Get book by ID
@GetMapping("/{id}")
public ResponseEntity<Book> getBookById(@PathVariable Long id) {

    return bookService.getBookById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
}

// Create book
@PostMapping
public ResponseEntity<Book> createBook(@RequestBody Book book) {

    Book savedBook = bookService.createBook(book);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(savedBook);
}

// Update book
@PutMapping("/{id}")
public ResponseEntity<Book> updateBook(
        @PathVariable Long id,
        @RequestBody Book book) {

    return bookService.updateBook(id, book)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
}

// Delete book
@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteBook(@PathVariable Long id) {

    if (!bookService.deleteBook(id)) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.noContent().build();
}

}
