package com.example.grocery.service;

import com.example.grocery.dto.GroceryItemRequest;
import com.example.grocery.exception.ConflictException;
import com.example.grocery.exception.ResourceNotFoundException;
import com.example.grocery.model.GroceryItem;
import com.example.grocery.repository.GroceryItemRepository;
import com.example.grocery.repository.GroceryOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class GroceryItemService {
    private final GroceryItemRepository items;
    private final GroceryOrderRepository orders;
    public GroceryItemService(GroceryItemRepository items, GroceryOrderRepository orders) {
        this.items = items; this.orders = orders;
    }
    @Transactional public GroceryItem create(GroceryItemRequest r) { return items.save(copy(new GroceryItem(), r)); }
    @Transactional(readOnly = true) public List<GroceryItem> findAll() { return items.findAll(); }
    @Transactional(readOnly = true) public GroceryItem findById(Long id) {
        return items.findById(id).orElseThrow(() -> new ResourceNotFoundException("Grocery item not found with id " + id));
    }
    @Transactional public GroceryItem update(Long id, GroceryItemRequest r) { return items.save(copy(findById(id), r)); }
    @Transactional public void delete(Long id) {
        findById(id);
        if (orders.existsByItemsId(id)) throw new ConflictException("Grocery item cannot be deleted while orders reference it");
        items.deleteById(id);
    }
    private GroceryItem copy(GroceryItem i, GroceryItemRequest r) {
        i.setName(r.name()); i.setCategory(r.category()); i.setPrice(r.price()); i.setQuantity(r.quantity()); return i;
    }
}
