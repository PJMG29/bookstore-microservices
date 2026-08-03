package com.example.bookstore.service;

import com.example.bookstore.dto.AuthorRequestDto;
import com.example.bookstore.dto.AuthorResponseDto;
import java.util.List;

public interface AuthorService {
    AuthorResponseDto createAuthor(AuthorRequestDto request);
    AuthorResponseDto getAuthorById(Long id);
    List<AuthorResponseDto> getAllAuthorsWithBooks();
}
