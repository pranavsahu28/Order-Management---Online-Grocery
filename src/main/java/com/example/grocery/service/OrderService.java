package com.example.grocery.service;

import com.example.grocery.dto.OrderRequest;
import com.example.grocery.dto.OrderResponse;
import com.example.grocery.exception.ResourceNotFoundException;
import com.example.grocery.model.GroceryItem;
import com.example.grocery.model.GroceryOrder;
import com.example.grocery.repository.CustomerRepository;
import com.example.grocery.repository.GroceryItemRepository;
import com.example.grocery.repository.GroceryOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {
    private final GroceryOrderRepository orders;
    private final CustomerRepository customers;
    private final GroceryItemRepository items;
    public OrderService(GroceryOrderRepository orders, CustomerRepository customers, GroceryItemRepository items) {
        this.orders = orders; this.customers = customers; this.items = items;
    }
    @Transactional public OrderResponse create(OrderRequest request) { return toResponse(save(new GroceryOrder(), request)); }
    @Transactional(readOnly = true) public List<OrderResponse> findAll() { return orders.findAll().stream().map(this::toResponse).toList(); }
    @Transactional(readOnly = true) public OrderResponse findById(Long id) { return toResponse(entity(id)); }
    @Transactional public OrderResponse update(Long id, OrderRequest request) { return toResponse(save(entity(id), request)); }
    @Transactional public void delete(Long id) { orders.delete(entity(id)); }

    private GroceryOrder save(GroceryOrder order, OrderRequest request) {
        order.setCustomer(customers.findById(request.customerId()).orElseThrow(() ->
                new ResourceNotFoundException("Customer not found with id " + request.customerId())));
        List<GroceryItem> found = items.findAllById(request.groceryItemIds());
        if (found.size() != request.groceryItemIds().size()) {
            Set<Long> foundIds = found.stream().map(GroceryItem::getId).collect(java.util.stream.Collectors.toSet());
            Long missing = request.groceryItemIds().stream().filter(id -> !foundIds.contains(id)).findFirst().orElse(null);
            throw new ResourceNotFoundException("Grocery item not found with id " + missing);
        }
        order.setItems(new LinkedHashSet<>(found));
        order.setOrderDate(request.orderDate() == null ? LocalDateTime.now() : request.orderDate());
        order.setTotalPrice(found.stream().map(GroceryItem::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
        return orders.save(order);
    }
    private GroceryOrder entity(Long id) {
        return orders.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + id));
    }
    private OrderResponse toResponse(GroceryOrder o) {
        var c = new OrderResponse.CustomerSummary(o.getCustomer().getId(), o.getCustomer().getName(), o.getCustomer().getEmail());
        var itemDtos = o.getItems().stream().map(i -> new OrderResponse.ItemSummary(i.getId(), i.getName(), i.getCategory(), i.getPrice())).toList();
        return new OrderResponse(o.getId(), c, itemDtos, o.getOrderDate(), o.getTotalPrice());
    }
}
