package org.example.infrastructure.repository.jpa.outbox;

import org.example.infrastructure.persistence.entity.outbox.AssemblyResultRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface AssemblyResultDao extends JpaRepository<AssemblyResultRow, UUID> {
    @Query(value = """
            SELECT * FROM {h-schema}assembly_results
            WHERE processed_at IS NULL
            ORDER BY created_at, order_id LIMIT 100 FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<AssemblyResultRow> lockPending();
}
