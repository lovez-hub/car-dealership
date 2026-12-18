package org.example.infrastructure.persistence.entity.assembly;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.model.assembly.AssemblyOrderStatus;
import org.example.domain.model.assembly.AssemblyOrderType;
import org.example.infrastructure.persistence.entity.base.BaseJpaEntity;
import org.example.infrastructure.persistence.entity.part.PartJpaEntity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "assembly_order")
@Getter
@Setter
@NoArgsConstructor
public class AssemblyOrderJpaEntity extends BaseJpaEntity {

    @Column(name = "source_order_id", nullable = false, unique = true)
    private UUID sourceOrderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false)
    private AssemblyOrderType orderType;

    @Column(name = "car_id")
    private UUID carId;

    @Column(name = "car_model_id")
    private UUID carModelId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssemblyOrderStatus status;

    @Column(name = "assignee_id")
    private UUID assigneeId;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "assembly_order_required_parts",
            joinColumns = @JoinColumn(name = "assembly_order_id"),
            inverseJoinColumns = @JoinColumn(name = "part_id")
    )
    private Set<PartJpaEntity> requiredParts = new HashSet<>();
}
