package org.example.domain.model.part;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.model.valueobject.Money;

import java.util.Set;
import java.util.UUID;

@Getter
@EqualsAndHashCode
@ToString
public class Part {
    private final UUID id;
    private String name;
    private String description;
    private Money price;
    private int quantity;
    private final Set<UUID> compatibleCarModelIds;

    public Part(UUID id, String name, String description, Money price, int quantity, Set<UUID> compatibleCarModelIds) {
        if (name == null || name.isBlank()) {
            throw new DomainValidationException("Name must not be null or blank");
        }
        if (quantity < 0) {
            throw new DomainValidationException("Quantity must not be negative");
        }
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.compatibleCarModelIds = compatibleCarModelIds == null ? Set.of() : Set.copyOf(compatibleCarModelIds);
    }

    public void updateName(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new DomainValidationException("Name must not be null or blank");
        }
        this.name = newName;
    }

    public void updateDescription(String newDescription) {
        this.description = newDescription;
    }

    public void updatePrice(Money newPrice) {
        if (newPrice == null) {
            throw new DomainValidationException("Price must not be null");
        }
        this.price = newPrice;
    }

    public void updateQuantity(int newQuantity) {
        if (newQuantity < 0) {
            throw new DomainValidationException("Quantity must not be negative");
        }
        this.quantity = newQuantity;
    }
}
