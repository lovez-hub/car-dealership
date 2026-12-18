package org.example.application.service.assembly;

import org.example.domain.model.assembly.AssemblyOrder;
import org.example.domain.model.assembly.AssemblyOrderStatus;
import org.example.domain.model.assembly.AssemblyOrderType;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface AssemblyOrderService {
    AssemblyOrder create(UUID sourceOrderId, AssemblyOrderType type, UUID carId, UUID carModelId, Set<UUID> partIds);
    AssemblyOrder getById(UUID id);
    List<AssemblyOrder> getAll();
    AssemblyOrder updateStatus(UUID id, AssemblyOrderStatus status);
    AssemblyOrder assignTo(UUID id, UUID assigneeId);
    void delete(UUID id);
}
