package com.example.bookstore.repository;

import com.example.bookstore.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * BookRepository.java - talks to the database. Extending JpaRepository
 * gives us save/findById/findAll/delete for free, and Spring auto-writes
 * the SQL for our custom method names below.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Used to check "is this ISBN already in the catalog" before creating
    // a new book.
    Optional<Book> findByIsbn(String isbn);

    // Pageable lets the caller ask for "page 2, 10 results per page" -
    // this supports the "supports paging & keyword" requirement from the
    // project spec, since GET /api/books needs to handle a large catalog
    // without returning everything at once.
    // Page<Book> wraps the results plus metadata (total pages, total
    // results, etc.) that the client can use to build pagination controls.
    Page<Book> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);
}
