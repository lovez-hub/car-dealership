package org.example.domain.model.car;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.valueobject.Money;

import java.util.Set;
import java.util.UUID;

@Getter
@EqualsAndHashCode
@ToString
public class CarModel {
    private final UUID id;
    private final String name;
    private final String brand;
    private final Money price;
    private final Set<NodeType> requiredNodes;

    public CarModel(UUID id, String brand, String name, Money price, Set<NodeType> requiredNodes) {
        if (brand == null || brand.isBlank()) {
            throw new DomainValidationException("Brand must not be null or blank");
        }
        if (name == null || name.isBlank()) {
            throw new DomainValidationException("Name must not be null or blank");
        }
        if (price == null) {
            throw new DomainValidationException("Price must not be null");
        }
        this.id = id;
        this.brand = brand;
        this.name = name;
        this.price = price;
        this.requiredNodes = requiredNodes == null ? Set.of() : Set.copyOf(requiredNodes);
    }
}
