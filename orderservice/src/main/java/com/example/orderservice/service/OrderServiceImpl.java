package com.example.orderservice.service;

import com.example.orderservice.dto.OrderPlacedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import com.example.orderservice.client.*;
import com.example.orderservice.dto.OrderRequestDto;
import com.example.orderservice.dto.OrderResponseDto;
import com.example.orderservice.entity.Order;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final BookServiceClient bookServiceClient;
    private final PaymentServiceClient paymentServiceClient;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    @Override
    @Transactional
    public OrderResponseDto placeOrder(OrderRequestDto request) {
        BookClientResponse book = bookServiceClient.getBookById(request.getBookId());
        double totalPrice = book.getPrice() * request.getQuantity();

        PaymentClientResponse payment = processPaymentWithCircuitBreaker(request.getBookId(), totalPrice);
        String finalStatus = "SUCCESS".equals(payment.getStatus()) ? "PAID" : "FAILED";

        Order order = Order.builder()
                .bookId(request.getBookId())
                .quantity(request.getQuantity())
                .totalPrice(totalPrice)
                .status(finalStatus)
                .build();

        Order saved = orderRepository.save(order);
        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .orderId(saved.getId())
                .bookId(saved.getBookId())
                .bookTitle(book.getTitle())
                .quantity(saved.getQuantity())
                .totalPrice(saved.getTotalPrice())
                .status(saved.getStatus())
                .build();

        try {
            kafkaTemplate.send("order-placed-topic", event);
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(getClass())
                    .error("Failed to publish OrderPlacedEvent for order {}: {}", saved.getId(), e.getMessage());
        }

        return OrderResponseDto.builder()
                .id(saved.getId()).bookId(saved.getBookId()).bookTitle(book.getTitle())
                .quantity(saved.getQuantity()).totalPrice(saved.getTotalPrice()).status(saved.getStatus())
                .build();
    }

    @CircuitBreaker(name = "paymentService", fallbackMethod = "paymentFallback")
    public PaymentClientResponse processPaymentWithCircuitBreaker(Long bookId, double amount) {
        PaymentClientRequest req = PaymentClientRequest.builder().orderId(bookId).amount(amount).build();
        return paymentServiceClient.processPayment(req);
    }

    public PaymentClientResponse paymentFallback(Long bookId, double amount, Throwable t) {
        return PaymentClientResponse.builder().orderId(bookId).amount(amount).status("FAILED").build();
    }

    @Override
    public OrderResponseDto getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        BookClientResponse book = bookServiceClient.getBookById(order.getBookId());

        return OrderResponseDto.builder()
                .id(order.getId()).bookId(order.getBookId()).bookTitle(book.getTitle())
                .quantity(order.getQuantity()).totalPrice(order.getTotalPrice()).status(order.getStatus())
                .build();
    }
}