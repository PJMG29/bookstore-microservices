package com.example.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "book-service", url = "${services.book-service.url}")
public interface BookServiceClient {
    @GetMapping("/api/books/{id}")
    BookClientResponse getBookById(@PathVariable("id") Long id);
}
