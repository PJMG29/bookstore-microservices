package com.example.bookstore.repository;

import com.example.bookstore.entity.Author;
import com.example.bookstore.entity.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Test
    void findByIsbn_returnsBook_whenIsbnExists() {
        Author author = authorRepository.save(Author.builder().name("Robert C. Martin").build());
        Book book = Book.builder()
                .title("Clean Code")
                .author(author)
                .isbn("9780132350884")
                .price(39.99)
                .stock(5)
                .build();
        bookRepository.save(book);

        var result = bookRepository.findByIsbn("9780132350884");

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Clean Code");
    }

    @Test
    void findByIsbn_returnsEmpty_whenIsbnDoesNotExist() {
        var result = bookRepository.findByIsbn("0000000000000");
        assertThat(result).isEmpty();
    }

    @Test
    void findByTitleContainingIgnoreCase_matchesPartialAndDifferentCase() {
        Author author = authorRepository.save(Author.builder().name("Joshua Bloch").build());
        bookRepository.save(Book.builder()
                .title("Effective Java").author(author).isbn("9780134685991")
                .price(45.99).stock(10).build());

        var results = bookRepository.findByTitleContainingIgnoreCase("java", PageRequest.of(0, 10));

        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getContent().get(0).getTitle()).isEqualTo("Effective Java");
    }
}