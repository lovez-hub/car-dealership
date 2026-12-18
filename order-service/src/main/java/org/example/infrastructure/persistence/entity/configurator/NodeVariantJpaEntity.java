package org.example.infrastructure.persistence.entity.configurator;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.model.configurator.NodeType;
import org.example.infrastructure.persistence.entity.base.BaseJpaEntity;
import org.example.infrastructure.persistence.entity.embeddable.MoneyEmbeddable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "node_variant")
@Getter
@Setter
@NoArgsConstructor
public class NodeVariantJpaEntity extends BaseJpaEntity {
    private String name;

    @Enumerated(EnumType.STRING)
    private NodeType nodeType;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "value", column = @Column(name = "value"))
    })
    private MoneyEmbeddable surcharge;

    @Column(name = "is_default")
    private boolean defaultOption;

    @ElementCollection
    @CollectionTable(name = "node_variant_compatible_models", joinColumns = @JoinColumn(name = "node_variant_id"))
    @Column(name = "car_model_id")
    private Set<UUID> compatibleModelIds = new HashSet<>();
}
