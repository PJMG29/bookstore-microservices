package com.example.bookstore.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthorRequestDto {
    @NotBlank(message = "Author name is required")
    private String name;
}
