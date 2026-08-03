package com.example.bookstore.service;

import com.example.bookstore.dto.BookRequestDto;
import com.example.bookstore.dto.BookResponseDto;
import com.example.bookstore.entity.Author;
import com.example.bookstore.entity.Book;
import com.example.bookstore.exception.DuplicateResourceException;
import com.example.bookstore.exception.ResourceNotFoundException;
import com.example.bookstore.repository.AuthorRepository;
import com.example.bookstore.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * BookServiceImplTest.java - a UNIT test. This means we test
 * BookServiceImpl completely in isolation from the real database, the
 * real web server, everything - we only test the actual DECISION LOGIC
 * inside the class itself (does it throw the right exception, does it
 * call save() with the right data, etc).
 *
 * @ExtendWith(MockitoExtension.class) tells JUnit "let Mockito set up
 * and manage the fake objects (@Mock) for this test class."
 */
@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    // @Mock creates a completely FAKE BookRepository - it doesn't touch
    // any real database at all. By default, every method on it just
    // returns null/empty/false until we explicitly tell it what to
    // return with when(...).thenReturn(...) below.
    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    // @InjectMocks creates a REAL BookServiceImpl, but automatically
    // wires in the FAKE bookRepository and authorRepository above into
    // its constructor - so we're testing real business logic, just
    // against fake data sources.
    @InjectMocks
    private BookServiceImpl bookService;

    private Author testAuthor;
    private BookRequestDto validRequest;

    // Runs before EVERY single test method below - sets up fresh test
    // data each time, so tests can't accidentally affect each other by
    // sharing state.
    @BeforeEach
    void setUp() {
        testAuthor = Author.builder().id(1L).name("Joshua Bloch").build();

        validRequest = BookRequestDto.builder()
                .title("Effective Java")
                .authorId(1L)
                .isbn("9780134685991")
                .price(45.99)
                .stock(10)
                .build();
    }

    @Test
    void createBook_savesSuccessfully_whenIsbnAndAuthorAreValid() {
        // ARRANGE: tell the fake repositories what to return when called
        // with these specific arguments - this is how we simulate "no
        // duplicate exists yet" and "this author exists."
        when(bookRepository.findByIsbn("9780134685991")).thenReturn(Optional.empty());
        when(authorRepository.findById(1L)).thenReturn(Optional.of(testAuthor));

        // any(Book.class) matches WHATEVER Book object gets passed to
        // save() - we don't care about the exact object here, just that
        // whatever's passed back out gets returned with an id attached,
        // simulating what a real database save would do.
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> {
            Book b = invocation.getArgument(0);
            b.setId(1L);
            return b;
        });

        // ACT: call the real method we're testing
        BookResponseDto result = bookService.createBook(validRequest);

        // ASSERT: check the outcome matches what we expect
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Effective Java");
        assertThat(result.getAuthorName()).isEqualTo("Joshua Bloch");

        // Also verify save() was actually CALLED exactly once - proves
        // our service didn't skip saving or accidentally save twice.
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void createBook_throwsDuplicateResourceException_whenIsbnAlreadyExists() {
        Book existingBook = Book.builder().id(99L).isbn("9780134685991").build();

        // Simulate "this ISBN is already taken" by returning a non-empty
        // Optional.
        when(bookRepository.findByIsbn("9780134685991")).thenReturn(Optional.of(existingBook));

        // assertThatThrownBy runs the code and expects it to throw -
        // if it DOESN'T throw, this test fails immediately.
        assertThatThrownBy(() -> bookService.createBook(validRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("9780134685991");

        // Proves we never even got as far as trying to save - the
        // duplicate check correctly short-circuited everything after it.
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void createBook_throwsResourceNotFoundException_whenAuthorDoesNotExist() {
        when(bookRepository.findByIsbn("9780134685991")).thenReturn(Optional.empty());
        // Simulate "no author with this id exists."
        when(authorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.createBook(validRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Author not found");

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void getBookById_throwsResourceNotFoundException_whenBookDoesNotExist() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }
}