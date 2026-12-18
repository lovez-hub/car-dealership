package org.example.infrastructure.persistence.entity.part;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.infrastructure.persistence.entity.base.BaseJpaEntity;
import org.example.infrastructure.persistence.entity.embeddable.MoneyEmbeddable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "part")
@Getter
@Setter
@NoArgsConstructor
public class PartJpaEntity extends BaseJpaEntity {
    private String name;
    private String description;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "value", column = @Column(name = "value"))
    })
    private MoneyEmbeddable price;

    private int quantity;

    @ElementCollection
    @CollectionTable(name = "part_compatible_models", joinColumns = @JoinColumn(name = "part_id"))
    @Column(name = "car_model_id")
    private Set<UUID> compatibleCarModelIds = new HashSet<>();
}
