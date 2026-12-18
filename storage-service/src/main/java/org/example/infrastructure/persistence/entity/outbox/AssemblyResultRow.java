package org.example.infrastructure.persistence.entity.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.infrastructure.messaging.event.OrderAssemblyResultEvent;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "assembly_results")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssemblyResultRow {
    @Id
    private UUID orderId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private OrderAssemblyResultEvent payload;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant processedAt;

    @Version
    private Long version;

    public AssemblyResultRow(OrderAssemblyResultEvent payload) {
        this.orderId = payload.orderId();
        this.payload = payload;
        this.createdAt = Instant.now();
    }

    public void markPublished() {
        processedAt = Instant.now();
    }
}
