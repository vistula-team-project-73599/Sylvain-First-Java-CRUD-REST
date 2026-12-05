package com.example.crud_with_vaadin;

/**
 * Thrown when a customer with the given id does not exist.
 * ApiExceptionHandler turns it into a 404 Not Found response.
 */
public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(Long id) {
        super("Customer with id " + id + " not found");
    }
}
