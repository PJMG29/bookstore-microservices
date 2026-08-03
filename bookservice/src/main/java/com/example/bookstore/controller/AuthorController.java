package com.example.bookstore.controller;

import com.example.bookstore.dto.AuthorRequestDto;
import com.example.bookstore.dto.AuthorResponseDto;
import com.example.bookstore.service.AuthorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    @PostMapping
    public ResponseEntity<AuthorResponseDto> createAuthor(@Valid @RequestBody AuthorRequestDto request) {
        AuthorResponseDto created = authorService.createAuthor(request);
        URI location = URI.create("/api/authors/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuthorResponseDto> getAuthorById(@PathVariable Long id) {
        return ResponseEntity.ok(authorService.getAuthorById(id));
    }

    @GetMapping("/with-books")
    public ResponseEntity<List<AuthorResponseDto>> getAllAuthorsWithBooks() {
        return ResponseEntity.ok(authorService.getAllAuthorsWithBooks());
    }
}