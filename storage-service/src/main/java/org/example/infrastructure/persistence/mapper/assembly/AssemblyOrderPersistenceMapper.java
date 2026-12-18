package org.example.infrastructure.persistence.mapper.assembly;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.assembly.AssemblyOrder;
import org.example.infrastructure.persistence.entity.assembly.AssemblyOrderJpaEntity;
import org.example.infrastructure.persistence.entity.part.PartJpaEntity;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AssemblyOrderPersistenceMapper {

    public AssemblyOrder toDomain(AssemblyOrderJpaEntity entity) {
        Set<UUID> partIds = entity.getRequiredParts().stream()
                .map(PartJpaEntity::getId)
                .collect(Collectors.toSet());
        return new AssemblyOrder(
                entity.getId(),
                entity.getSourceOrderId(),
                entity.getOrderType(),
                entity.getCarId(),
                entity.getCarModelId(),
                partIds,
                entity.getAssigneeId(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }

    public AssemblyOrderJpaEntity toEntity(AssemblyOrder domain, Set<PartJpaEntity> parts) {
        AssemblyOrderJpaEntity entity = new AssemblyOrderJpaEntity();
        entity.setId(domain.getId());
        entity.setSourceOrderId(domain.getSourceOrderId());
        entity.setOrderType(domain.getOrderType());
        entity.setCarId(domain.getCarId());
        entity.setCarModelId(domain.getCarModelId());
        entity.setStatus(domain.getStatus());
        entity.setAssigneeId(domain.getAssigneeId());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setRequiredParts(parts);
        return entity;
    }
}
