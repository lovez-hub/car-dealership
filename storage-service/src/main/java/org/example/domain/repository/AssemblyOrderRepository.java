package org.example.domain.repository;

import org.example.domain.model.assembly.AssemblyOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssemblyOrderRepository {
    AssemblyOrder save(AssemblyOrder order);
    Optional<AssemblyOrder> findById(UUID id);
    Optional<AssemblyOrder> findBySourceOrderId(UUID sourceOrderId);
    List<AssemblyOrder> findAll();
    void deleteById(UUID id);
}
