package com.example.grocery.service;

import com.example.grocery.dto.CustomerRequest;
import com.example.grocery.exception.ConflictException;
import com.example.grocery.exception.ResourceNotFoundException;
import com.example.grocery.model.Customer;
import com.example.grocery.repository.CustomerRepository;
import com.example.grocery.repository.GroceryOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customers;
    private final GroceryOrderRepository orders;

    public CustomerService(CustomerRepository customers, GroceryOrderRepository orders) {
        this.customers = customers; this.orders = orders;
    }
    @Transactional public Customer create(CustomerRequest request) {
        if (customers.existsByEmail(request.email())) throw new ConflictException("Email is already registered");
        return customers.save(copy(new Customer(), request));
    }
    @Transactional(readOnly = true) public List<Customer> findAll() { return customers.findAll(); }
    @Transactional(readOnly = true) public Customer findById(Long id) {
        return customers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + id));
    }
    @Transactional public Customer update(Long id, CustomerRequest request) {
        Customer customer = findById(id);
        if (customers.existsByEmailAndIdNot(request.email(), id)) throw new ConflictException("Email is already registered");
        return customers.save(copy(customer, request));
    }
    @Transactional public void delete(Long id) {
        findById(id);
        if (orders.existsByCustomerId(id)) throw new ConflictException("Customer cannot be deleted while orders reference it");
        customers.deleteById(id);
    }
    private Customer copy(Customer c, CustomerRequest r) {
        c.setName(r.name()); c.setEmail(r.email()); c.setAddress(r.address()); c.setPhone(r.phone()); return c;
    }
}
