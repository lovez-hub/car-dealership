package org.example.infrastructure.persistence.entity.configurator;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.model.configurator.NodeType;
import org.example.infrastructure.persistence.entity.base.BaseJpaEntity;
import org.example.infrastructure.persistence.entity.car.CarModelJpaEntity;

import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "car_configuration")
@Getter
@Setter
@NoArgsConstructor
public class CarConfigurationJpaEntity extends BaseJpaEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_model_id")
    private CarModelJpaEntity carModel;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "car_configuration_nodes",
            joinColumns = @JoinColumn(name = "car_configuration_id"),
            inverseJoinColumns = @JoinColumn(name = "node_variant_id")
    )
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "node_type")
    private Map<NodeType, NodeVariantJpaEntity> selectedNodes = new HashMap<>();
}
