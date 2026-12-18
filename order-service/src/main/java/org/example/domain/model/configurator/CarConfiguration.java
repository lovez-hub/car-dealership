package org.example.domain.model.configurator;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.exceptions.IncompatibleComponentException;
import org.example.domain.model.car.CarModel;
import org.example.domain.model.valueobject.Money;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class CarConfiguration {
    @EqualsAndHashCode.Include
    private final UUID id;
    private final CarModel carModel;
    private final Map<NodeType, NodeVariant> selectedNodes;

    public CarConfiguration(UUID id, CarModel carModel, Map<NodeType, NodeVariant> selectedNodes) {
        if (carModel == null) {
            throw new DomainValidationException("Car model cannot be null");
        }
        if (selectedNodes == null || selectedNodes.isEmpty()) {
            throw new DomainValidationException("Configuration can't be null or empty");
        }

        Set<NodeType> missingNodes = carModel.getRequiredNodes().stream()
                .filter(node -> !selectedNodes.containsKey(node))
                .collect(Collectors.toSet());

        if (!missingNodes.isEmpty()) {
            throw new DomainValidationException(
                    "Missing required node(s): " + missingNodes.stream()
                            .map(NodeType::name)
                            .collect(Collectors.joining(", "))
            );
        }

        List<String> incompatible = selectedNodes.values().stream()
                .filter(variant -> !variant.isCompatibleWith(carModel))
                .map(variant -> variant.getName() + " (" + variant.getNodeType() + ")")
                .toList();

        if (!incompatible.isEmpty()) {
            throw new IncompatibleComponentException(
                    "Incompatible component(s) for model " + carModel.getName() + ": "
                            + String.join(", ", incompatible)
            );
        }

        this.id = id;
        this.carModel = carModel;
        this.selectedNodes = Collections.unmodifiableMap(selectedNodes);
    }

    public Money getTotalPrice() {
        Money extra = selectedNodes.values().stream()
                .map(NodeVariant::getSurcharge)
                .reduce(Money.zero(), Money::add);
        return carModel.getPrice().add(extra);
    }
}
