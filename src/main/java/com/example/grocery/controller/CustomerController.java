package com.example.grocery.controller;

import com.example.grocery.dto.CustomerRequest;
import com.example.grocery.model.Customer;
import com.example.grocery.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController @RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService service;
    public CustomerController(CustomerService service) { this.service = service; }
    @PostMapping public ResponseEntity<Customer> create(@Valid @RequestBody CustomerRequest request) {
        Customer saved = service.create(request); return ResponseEntity.created(URI.create("/api/customers/" + saved.getId())).body(saved);
    }
    @GetMapping public List<Customer> all() { return service.findAll(); }
    @GetMapping("/{id}") public Customer one(@PathVariable Long id) { return service.findById(id); }
    @PutMapping("/{id}") public Customer update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.delete(id); }
}
