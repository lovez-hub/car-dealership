package org.example.infrastructure.repository.jpa.stockorder;

import org.example.infrastructure.persistence.entity.order.StockOrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockOrderDao extends JpaRepository<StockOrderJpaEntity, UUID> {
    Optional<StockOrderJpaEntity> findByIdAndRemovedFalse(UUID id);

    List<StockOrderJpaEntity> findAllByRemovedFalse();

    List<StockOrderJpaEntity> findAllByClient_IdAndRemovedFalse(UUID clientId);

    @Query("select o.client.id from StockOrderJpaEntity o where o.id = :id and o.removed = false")
    Optional<UUID> findClientIdById(@Param("id") UUID id);
}
