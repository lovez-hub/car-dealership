package org.example.infrastructure.repository.jpa.outbox;

import org.example.infrastructure.persistence.entity.outbox.OutboxEventJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OutboxEventDao extends JpaRepository<OutboxEventJpaEntity, UUID> {
    List<OutboxEventJpaEntity> findTop100ByProcessedAtIsNullOrderByCreatedAtAsc();
}
