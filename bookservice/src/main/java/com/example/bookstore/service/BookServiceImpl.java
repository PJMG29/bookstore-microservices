package com.example.bookstore.service;

import com.example.bookstore.dto.BookRequestDto;
import com.example.bookstore.dto.BookResponseDto;
import com.example.bookstore.entity.Author;
import com.example.bookstore.entity.Book;
import com.example.bookstore.exception.DuplicateResourceException;
import com.example.bookstore.exception.ResourceNotFoundException;
import com.example.bookstore.repository.AuthorRepository;
import com.example.bookstore.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    @Override
    @Transactional
    public BookResponseDto createBook(BookRequestDto request) {
        bookRepository.findByIsbn(request.getIsbn()).ifPresent(existing -> {
            throw new DuplicateResourceException(
                    "A book with ISBN '" + request.getIsbn() + "' already exists");
        });

        Author author = authorRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Author not found with id: " + request.getAuthorId()));

        Book book = Book.builder()
                .title(request.getTitle())
                .author(author)
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .stock(request.getStock())
                .publishedDate(request.getPublishedDate())
                .build();

        Book saved = bookRepository.save(book);
        return toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponseDto getBookById(Long id) {
        Book book = findBookOrThrow(id);
        return toResponseDto(book);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponseDto> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(this::toResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponseDto> searchBooks(String keyword, Pageable pageable) {
        return bookRepository.findByTitleContainingIgnoreCase(keyword, pageable)
                .map(this::toResponseDto);
    }

    @Override
    @Transactional
    public BookResponseDto updateBook(Long id, BookRequestDto request) {
        Book book = findBookOrThrow(id);

        if (!book.getIsbn().equals(request.getIsbn())) {
            bookRepository.findByIsbn(request.getIsbn()).ifPresent(existing -> {
                throw new DuplicateResourceException(
                        "A book with ISBN '" + request.getIsbn() + "' already exists");
            });
        }

        Author author = authorRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Author not found with id: " + request.getAuthorId()));

        book.setTitle(request.getTitle());
        book.setAuthor(author);
        book.setIsbn(request.getIsbn());
        book.setPrice(request.getPrice());
        book.setStock(request.getStock());
        book.setPublishedDate(request.getPublishedDate());

        Book updated = bookRepository.save(book);
        return toResponseDto(updated);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        Book book = findBookOrThrow(id);
        bookRepository.delete(book);
    }

    private Book findBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    private BookResponseDto toResponseDto(Book book) {
        return BookResponseDto.builder()
                .id(book.getId())
                .title(book.getTitle())
                .authorId(book.getAuthor().getId())
                .authorName(book.getAuthor().getName())
                .isbn(book.getIsbn())
                .price(book.getPrice())
                .stock(book.getStock())
                .publishedDate(book.getPublishedDate())
                .coverUrl(book.getCoverUrl())
                .build();
    }
}