package org.example.infrastructure.repository.jpa.customorder;

import org.example.infrastructure.persistence.entity.order.CustomOrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomOrderDao extends JpaRepository<CustomOrderJpaEntity, UUID> {
    Optional<CustomOrderJpaEntity> findByIdAndRemovedFalse(UUID id);

    List<CustomOrderJpaEntity> findAllByRemovedFalse();

    List<CustomOrderJpaEntity> findAllByClient_IdAndRemovedFalse(UUID clientId);

    @Query("select o.client.id from CustomOrderJpaEntity o where o.id = :id and o.removed = false")
    Optional<UUID> findClientIdById(@Param("id") UUID id);
}
