package org.example.domain.repository;

import org.example.domain.model.order.CustomOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomOrderRepository {
    void save(CustomOrder order);

    Optional<CustomOrder> findById(UUID id);

    Optional<CustomOrder> findForUpdate(UUID id);

    List<CustomOrder> findAll();

    List<CustomOrder> findByClientId(UUID clientId);

    Optional<UUID> findClientIdById(UUID id);
}
