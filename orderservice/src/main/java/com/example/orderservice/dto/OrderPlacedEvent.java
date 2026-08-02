package com.example.orderservice.dto;

import lombok.*;

/**
 * OrderPlacedEvent.java - this is the "message" that gets published to
 * Kafka whenever an order is successfully placed. Any number of other
 * services can independently listen for this event without
 * order-service needing to know or care who's listening - this is the
 * core idea behind event-driven architecture, as opposed to the direct
 * Feign calls we used for book-service/payment-service.
 */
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
