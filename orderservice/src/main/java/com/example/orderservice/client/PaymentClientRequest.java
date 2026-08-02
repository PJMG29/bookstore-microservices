package com.example.orderservice.client;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentClientRequest {
    private Long orderId;
    private Double amount;
}
