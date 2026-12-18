package org.example.domain.model.valueobject;

import org.example.domain.exceptions.DomainValidationException;

public record Email(String value) {
    public Email {
        if (value == null || !value.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new DomainValidationException("Invalid email address");
        }
    }
}
