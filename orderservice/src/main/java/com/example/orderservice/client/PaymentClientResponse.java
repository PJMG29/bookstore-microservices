package com.example.orderservice.client;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentClientResponse {
    private Long id;
    private Long orderId;
    private Double amount;
    private String status;
}
