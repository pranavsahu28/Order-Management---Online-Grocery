package com.example.grocery.controller;

import com.example.grocery.dto.GroceryItemRequest;
import com.example.grocery.model.GroceryItem;
import com.example.grocery.service.GroceryItemService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController @RequestMapping("/api/grocery-items")
public class GroceryItemController {
    private final GroceryItemService service;
    public GroceryItemController(GroceryItemService service) { this.service = service; }
    @PostMapping public ResponseEntity<GroceryItem> create(@Valid @RequestBody GroceryItemRequest request) {
        GroceryItem saved = service.create(request); return ResponseEntity.created(URI.create("/api/grocery-items/" + saved.getId())).body(saved);
    }
    @GetMapping public List<GroceryItem> all() { return service.findAll(); }
    @GetMapping("/{id}") public GroceryItem one(@PathVariable Long id) { return service.findById(id); }
    @PutMapping("/{id}") public GroceryItem update(@PathVariable Long id, @Valid @RequestBody GroceryItemRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.delete(id); }
}
