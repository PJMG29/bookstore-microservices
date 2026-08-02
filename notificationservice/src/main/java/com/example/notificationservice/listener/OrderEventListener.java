package com.example.notificationservice.listener;

import com.example.notificationservice.dto.OrderPlacedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventListener.class);

    @KafkaListener(topics = "order-placed-topic", groupId = "notification-group")
    public void handleOrderPlaced(OrderPlacedEvent event) {
        logger.info("Notification: Order #{} placed for '{}' (x{}) - total ${} - status: {}",
                event.getOrderId(), event.getBookTitle(), event.getQuantity(),
                event.getTotalPrice(), event.getStatus());
    }
}
