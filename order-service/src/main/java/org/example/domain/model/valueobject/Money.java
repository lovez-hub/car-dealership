package org.example.domain.model.valueobject;

import org.example.domain.exceptions.DomainValidationException;

import java.math.BigDecimal;

public record Money(BigDecimal value) {
    public Money {
        if (value == null) {
            throw new DomainValidationException("Money must not be null");
        }
    }

    public Money add(Money other) {
        return new Money(this.value.add(other.value));
    }

    public Money subtract(Money other) {
        return new Money(this.value.subtract(other.value));
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO);
    }
}
