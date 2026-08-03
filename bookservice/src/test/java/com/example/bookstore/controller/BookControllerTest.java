package com.example.bookstore.controller;

import com.example.bookstore.dto.BookRequestDto;
import com.example.bookstore.dto.BookResponseDto;
import com.example.bookstore.exception.ResourceNotFoundException;
import com.example.bookstore.security.SecurityConfig;
import com.example.bookstore.security.JwtAuthFilter;
import com.example.bookstore.security.JwtService;
import com.example.bookstore.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@AutoConfigureMockMvc
@Import({SecurityConfig.class, JwtAuthFilter.class, JwtService.class})
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private BookService bookService;

    @Test
    void getBookById_returns200AndBook_whenBookExists() throws Exception {
        BookResponseDto response = BookResponseDto.builder()
                .id(1L).title("Effective Java").authorId(1L).authorName("Joshua Bloch")
                .isbn("9780134685991").price(45.99).stock(10)
                .build();

        when(bookService.getBookById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.authorName").value("Joshua Bloch"));
    }

    @Test
    void getBookById_returns404_whenBookDoesNotExist() throws Exception {
        when(bookService.getBookById(999L))
                .thenThrow(new ResourceNotFoundException("Book not found with id: 999"));

        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found with id: 999"));
    }

    @Test
    void createBook_returns403_whenNoAuthenticationProvided() throws Exception {
        BookRequestDto request = BookRequestDto.builder()
                .title("Clean Code").authorId(1L).isbn("9780132350884")
                .price(39.99).stock(5).build();

        mockMvc.perform(post("/api/books")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createBook_returns201_whenAuthenticatedAsAdmin() throws Exception {
        BookRequestDto request = BookRequestDto.builder()
                .title("Clean Code").authorId(1L).isbn("9780132350884")
                .price(39.99).stock(5).build();

        BookResponseDto response = BookResponseDto.builder()
                .id(2L).title("Clean Code").authorId(1L).authorName("Robert C. Martin")
                .isbn("9780132350884").price(39.99).stock(5)
                .build();

        when(bookService.createBook(any(BookRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/books")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createBook_returns403_whenAuthenticatedAsRegularUser() throws Exception {
        BookRequestDto request = BookRequestDto.builder()
                .title("Clean Code").authorId(1L).isbn("9780132350884")
                .price(39.99).stock(5).build();

        mockMvc.perform(post("/api/books")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void getAllBooks_returns200_withoutAnyAuthentication() throws Exception {
        BookResponseDto book = BookResponseDto.builder()
                .id(1L).title("Effective Java").authorId(1L).authorName("Joshua Bloch")
                .isbn("9780134685991").price(45.99).stock(10)
                .build();

        when(bookService.getAllBooks(any())).thenReturn(new PageImpl<>(List.of(book)));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Effective Java"));
    }
}