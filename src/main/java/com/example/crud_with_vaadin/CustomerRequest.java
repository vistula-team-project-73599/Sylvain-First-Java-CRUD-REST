package com.example.crud_with_vaadin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Data sent by the client when creating (POST) or updating (PUT) a customer.
 * The id is not part of the request: the database generates it.
 * The annotations are checked automatically when the controller uses @Valid.
 */
public record CustomerRequest(
        @NotBlank(message = "First name is required")
        String firstName,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        String email
) {
}
