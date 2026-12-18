package org.example.infrastructure.repository.jpa.assembly;

import org.example.infrastructure.persistence.entity.assembly.AssemblyOrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AssemblyOrderDao extends JpaRepository<AssemblyOrderJpaEntity, UUID> {
    Optional<AssemblyOrderJpaEntity> findBySourceOrderId(UUID sourceOrderId);
}
