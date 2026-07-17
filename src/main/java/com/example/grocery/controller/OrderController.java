package com.example.grocery.controller;

import com.example.grocery.dto.OrderRequest;
import com.example.grocery.dto.OrderResponse;
import com.example.grocery.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController @RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service) { this.service = service; }
    @PostMapping public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request) {
        OrderResponse saved = service.create(request); return ResponseEntity.created(URI.create("/api/orders/" + saved.id())).body(saved);
    }
    @GetMapping public List<OrderResponse> all() { return service.findAll(); }
    @GetMapping("/{id}") public OrderResponse one(@PathVariable Long id) { return service.findById(id); }
    @PutMapping("/{id}") public OrderResponse update(@PathVariable Long id, @Valid @RequestBody OrderRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.delete(id); }
}
