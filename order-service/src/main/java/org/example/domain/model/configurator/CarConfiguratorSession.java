package org.example.domain.model.configurator;

import lombok.Getter;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.exceptions.IncompatibleComponentException;
import org.example.domain.model.car.CarModel;
import org.example.domain.model.valueobject.Money;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
public class CarConfiguratorSession {
    private final CarModel carModel;
    private final Map<NodeType, NodeVariant> selectedNodes = new EnumMap<>(NodeType.class);

    public CarConfiguratorSession(CarModel carModel) {
        if (carModel == null) {
            throw new DomainValidationException("Car model cannot be null");
        }
        this.carModel = carModel;
    }

    public CarConfiguratorSession selectNode(NodeVariant variant) {
        if (variant == null) {
            throw new DomainValidationException("Variant cannot be null");
        }
        if (!variant.isCompatibleWith(carModel)) {
            throw new IncompatibleComponentException(
                    "Selected " + variant.getName() + " is not compatible with model " + carModel.getName()
            );
        }
        selectedNodes.put(variant.getNodeType(), variant);
        return this;
    }

    public Money getCurrentPrice() {
        Money extra = selectedNodes.values().stream()
                .map(NodeVariant::getSurcharge)
                .reduce(Money.zero(), Money::add);
        return carModel.getPrice().add(extra);
    }

    public Map<NodeType, NodeVariant> getSelectedNodes() {
        return Map.copyOf(selectedNodes);
    }

    public List<NodeType> getMissingNodes() {
        return carModel.getRequiredNodes().stream()
                .filter(node -> !selectedNodes.containsKey(node))
                .toList();
    }

    public boolean isComplete() {
        return getMissingNodes().isEmpty();
    }

    public CarConfiguration build() {
        List<NodeType> missing = getMissingNodes();
        if (!missing.isEmpty()) {
            throw new DomainValidationException(
                    "Missing required node(s): " + missing.stream()
                            .map(NodeType::name)
                            .collect(Collectors.joining(", "))
            );
        }
        return new CarConfiguration(UUID.randomUUID(), carModel, new EnumMap<>(selectedNodes));
    }
}
