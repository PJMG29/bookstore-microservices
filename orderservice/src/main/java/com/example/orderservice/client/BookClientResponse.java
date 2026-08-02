package com.example.orderservice.client;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookClientResponse {
    private Long id;
    private String title;
    private Double price;
    private Integer stock;
}
