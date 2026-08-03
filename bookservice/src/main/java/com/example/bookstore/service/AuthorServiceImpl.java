package com.example.bookstore.service;

import com.example.bookstore.dto.AuthorRequestDto;
import com.example.bookstore.dto.AuthorResponseDto;
import com.example.bookstore.entity.Author;
import com.example.bookstore.entity.Book;
import com.example.bookstore.exception.ResourceNotFoundException;
import com.example.bookstore.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;

    @Override
    @Transactional
    public AuthorResponseDto createAuthor(AuthorRequestDto request) {
        Author author = Author.builder().name(request.getName()).build();
        Author saved = authorRepository.save(author);
        return AuthorResponseDto.builder()
                .id(saved.getId())
                .name(saved.getName())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorResponseDto getAuthorById(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + id));
        return AuthorResponseDto.builder()
                .id(author.getId())
                .name(author.getName())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthorResponseDto> getAllAuthorsWithBooks() {
        return authorRepository.findAllWithBooks().stream()
                .map(author -> AuthorResponseDto.builder()
                        .id(author.getId())
                        .name(author.getName())
                        .bookTitles(author.getBooks().stream().map(Book::getTitle).toList())
                        .build())
                .toList();
    }
}
