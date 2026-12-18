package org.example.infrastructure.repository.jpa.part;

import org.example.infrastructure.persistence.entity.part.PartJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PartDao extends JpaRepository<PartJpaEntity, UUID> {
    Optional<PartJpaEntity> findByIdAndRemovedFalse(UUID id);

    List<PartJpaEntity> findAllByRemovedFalse();
}
