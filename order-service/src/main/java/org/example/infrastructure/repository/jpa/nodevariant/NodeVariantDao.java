package org.example.infrastructure.repository.jpa.nodevariant;

import org.example.domain.model.configurator.NodeType;
import org.example.infrastructure.persistence.entity.configurator.NodeVariantJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NodeVariantDao extends JpaRepository<NodeVariantJpaEntity, UUID> {
    Optional<NodeVariantJpaEntity> findByIdAndRemovedFalse(UUID id);

    List<NodeVariantJpaEntity> findAllByRemovedFalse();

    List<NodeVariantJpaEntity> findByNodeTypeAndRemovedFalse(NodeType nodeType);

    List<NodeVariantJpaEntity> findByCompatibleModelIdsContainingAndRemovedFalse(UUID carModelId);
}
