package org.example.domain.model.configurator;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.model.car.CarModel;
import org.example.domain.model.valueobject.Money;

import java.util.Set;
import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class NodeVariant {
    @EqualsAndHashCode.Include
    private final UUID id;
    private final String name;
    private final NodeType nodeType;
    private final Money surcharge;
    private final boolean isDefault;
    private final Set<UUID> compatibleModelIds;

    public NodeVariant(UUID id, String name, NodeType nodeType, Money surcharge, boolean isDefault, Set<UUID> compatibleModelIds) {
        if (name == null || name.isBlank()) throw new DomainValidationException("Name cannot be null or blank");
        if (nodeType == null) throw new DomainValidationException("Node type cannot be null or blank");
        if (compatibleModelIds == null || compatibleModelIds.isEmpty())
            throw new DomainValidationException("Compatible model ids cannot be null or empty");
        this.id = id;
        this.name = name;
        this.nodeType = nodeType;
        this.surcharge = surcharge;
        this.isDefault = isDefault;
        this.compatibleModelIds = Set.copyOf(compatibleModelIds);
    }

    public boolean isCompatibleWith(CarModel model) {
        return compatibleModelIds.contains(model.getId());
    }
}
