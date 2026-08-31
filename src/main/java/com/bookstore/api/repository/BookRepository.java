package com.bookstore.api.repository;

import com.bookstore.api.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {

Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);

}
