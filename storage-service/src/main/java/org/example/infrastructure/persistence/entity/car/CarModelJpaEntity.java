package org.example.infrastructure.persistence.entity.car;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.model.configurator.NodeType;
import org.example.infrastructure.persistence.entity.base.BaseJpaEntity;
import org.example.infrastructure.persistence.entity.embeddable.MoneyEmbeddable;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "car_model")
@Getter
@Setter
@NoArgsConstructor
public class CarModelJpaEntity extends BaseJpaEntity {
    private String name;
    private String brand;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "value", column = @Column(name = "value"))
    })
    private MoneyEmbeddable price;

    @ElementCollection
    @CollectionTable(name = "car_model_required_nodes", joinColumns = @JoinColumn(name = "car_model_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "node_type")
    private Set<NodeType> requiredNodes = new HashSet<>();
}
