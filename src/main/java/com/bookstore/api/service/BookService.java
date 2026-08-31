package com.bookstore.api.service;

import com.bookstore.api.entity.Book;
import com.bookstore.api.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

private final BookRepository bookRepository;

public BookService(BookRepository bookRepository) {
    this.bookRepository = bookRepository;
}

// Get all books
public List<Book> getAllBooks() {
    return bookRepository.findAll();
}

// Get books with pagination
public Page<Book> getBooks(Pageable pageable) {
    return bookRepository.findAll(pageable);
}

// Search books by title
public Page<Book> searchByTitle(String title, Pageable pageable) {
    return bookRepository.findByTitleContainingIgnoreCase(title, pageable);
}

// Search books by author
public Page<Book> searchByAuthor(String author, Pageable pageable) {
    return bookRepository.findByAuthorContainingIgnoreCase(author, pageable);
}

// Get book by ID
public Optional<Book> getBookById(Long id) {
    return bookRepository.findById(id);
}

// Create book
public Book createBook(Book book) {
    return bookRepository.save(book);
}

// Update book
public Optional<Book> updateBook(Long id, Book updatedBook) {

    return bookRepository.findById(id).map(book -> {

        book.setTitle(updatedBook.getTitle());
        book.setAuthor(updatedBook.getAuthor());
        book.setGenre(updatedBook.getGenre());
        book.setIsbn(updatedBook.getIsbn());
        book.setPrice(updatedBook.getPrice());
        book.setDescription(updatedBook.getDescription());
        book.setStockQuantity(updatedBook.getStockQuantity());
        book.setImageUrl(updatedBook.getImageUrl());

        return bookRepository.save(book);
    });
}

// Delete book
public boolean deleteBook(Long id) {

    if (!bookRepository.existsById(id)) {
        return false;
    }

    bookRepository.deleteById(id);
    return true;
}

}
