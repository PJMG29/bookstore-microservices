package com.example.bookstore.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookResponseDto {
    private Long id;
    private String title;
    private Long authorId;
    private String authorName;
    private String isbn;
    private Double price;
    private Integer stock;
    private LocalDate publishedDate;
    private String coverUrl;
}

