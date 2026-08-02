package com.example.paymentservice.service;

import com.example.paymentservice.dto.PaymentRequestDto;
import com.example.paymentservice.dto.PaymentResponseDto;
import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public PaymentResponseDto processPayment(PaymentRequestDto request) {
        // MOCK payment logic - a real system would call Stripe/PayPal
        // here instead. Simple rule: anything over $1000 "fails."
        String status = request.getAmount() > 1000.0 ? "FAILED" : "SUCCESS";

        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .status(status)
                .build();

        Payment saved = paymentRepository.save(payment);

        return PaymentResponseDto.builder()
                .id(saved.getId())
                .orderId(saved.getOrderId())
                .amount(saved.getAmount())
                .status(saved.getStatus())
                .build();
    }
}
