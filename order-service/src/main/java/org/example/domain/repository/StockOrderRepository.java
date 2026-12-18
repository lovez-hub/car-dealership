package org.example.domain.repository;

import org.example.domain.model.order.StockOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockOrderRepository {
    void save(StockOrder order);

    Optional<StockOrder> findById(UUID id);

    Optional<StockOrder> findForUpdate(UUID id);

    List<StockOrder> findAll();

    List<StockOrder> findByClientId(UUID clientId);

    Optional<UUID> findClientIdById(UUID id);
}
