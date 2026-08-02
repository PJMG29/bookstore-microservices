package com.example.orderservice.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponseDto {
    private Long id;
    private Long bookId;
    private String bookTitle;
    private Integer quantity;
    private Double totalPrice;
    private String status;
}
