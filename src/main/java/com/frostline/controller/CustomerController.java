package com.frostline.controller;

import com.frostline.entity.Customer;
import com.frostline.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/customers")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerRepository customerRepository;

    @GetMapping
    public List<Customer> getAll(@RequestParam(required = false) String type,
                                 @RequestParam(required = false) String search) {
        if (search != null) return customerRepository.findByBusinessNameContainingIgnoreCase(search);
        if (type != null) return customerRepository.findByType(Customer.CustomerType.valueOf(type));
        return customerRepository.findByActiveTrue();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getById(@PathVariable Long id) {
        return customerRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Customer> create(@RequestBody Customer customer) {
        return ResponseEntity.ok(customerRepository.save(customer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(@PathVariable Long id, @RequestBody Customer updated) {
        return customerRepository.findById(id).map(c -> {
            c.setBusinessName(updated.getBusinessName());
            c.setType(updated.getType());
            c.setContactPerson(updated.getContactPerson());
            c.setPhone(updated.getPhone());
            c.setEmail(updated.getEmail());
            c.setAddress(updated.getAddress());
            c.setCity(updated.getCity());
            c.setGstin(updated.getGstin());
            c.setCreditLimit(updated.getCreditLimit());
            return ResponseEntity.ok(customerRepository.save(c));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        customerRepository.findById(id).ifPresent(c -> {
            c.setActive(false);
            customerRepository.save(c);
        });
        return ResponseEntity.ok("Customer deactivated");
    }
}
