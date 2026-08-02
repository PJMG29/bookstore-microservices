package com.example.notificationservice.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderPlacedEvent {
    private Long orderId;
    private Long bookId;
    private String bookTitle;
    private Integer quantity;
    private Double totalPrice;
    private String status;
}
