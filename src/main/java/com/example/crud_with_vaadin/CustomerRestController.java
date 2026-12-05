package com.example.crud_with_vaadin;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST API for customers. It uses the same CustomerRepository as the Vaadin GUI,
 * so changes made here are visible in the GUI and the other way round.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

    private final CustomerRepository repository;

    // Constructor injection: Spring passes in the repository bean
    public CustomerRestController(CustomerRepository repository) {
        this.repository = repository;
    }

    // GET /api/customers            -> all customers
    // GET /api/customers?name=John  -> customers whose first or last name contains "John"
    @GetMapping
    public List<Customer> getAll(@RequestParam(required = false) String name) {
        if (StringUtils.hasText(name)) {
            return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
        }
        return repository.findAll();
    }

    // GET /api/customers/{id} -> 200 OK, or 404 Not Found
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getById(@PathVariable Long id) {
        Customer customer = findCustomer(id);
        return ResponseEntity.ok(customer);
    }

    // POST /api/customers -> 201 Created + Location header pointing to the new customer
    @PostMapping
    public ResponseEntity<Customer> create(@Valid @RequestBody CustomerRequest request) {
        Customer customer = new Customer(request.firstName(), request.lastName(), request.email());
        Customer saved = repository.save(customer);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    // PUT /api/customers/{id} -> 200 OK with the updated customer, or 404 Not Found
    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        Customer customer = findCustomer(id);
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setEmail(request.email());
        return ResponseEntity.ok(repository.save(customer));
    }

    // DELETE /api/customers/{id} -> 204 No Content, or 404 Not Found
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Customer customer = findCustomer(id);
        repository.delete(customer);
        return ResponseEntity.noContent().build();
    }

    // Helper: load a customer or throw CustomerNotFoundException (-> 404)
    private Customer findCustomer(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }
}
