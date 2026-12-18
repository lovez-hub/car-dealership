package org.example.infrastructure.repository.jpa.outbox;

import org.example.infrastructure.persistence.entity.outbox.OutboxEventJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface OutboxEventDao extends JpaRepository<OutboxEventJpaEntity, UUID> {
    @Query(value = """
            SELECT * FROM {h-schema}outbox_events
            WHERE processed_at IS NULL
            ORDER BY created_at, id LIMIT 100 FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<OutboxEventJpaEntity> lockPending();

    List<OutboxEventJpaEntity> findTop100ByProcessedAtIsNullOrderByCreatedAtAsc();
}
