package org.example.application.service.assembly;

import lombok.RequiredArgsConstructor;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.model.assembly.AssemblyOrder;
import org.example.domain.model.assembly.AssemblyOrderStatus;
import org.example.domain.model.assembly.AssemblyOrderType;
import org.example.domain.repository.AssemblyOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefaultAssemblyOrderService implements AssemblyOrderService {

    private final AssemblyOrderRepository repository;

    @Override
    @Transactional
    public AssemblyOrder create(UUID sourceOrderId, AssemblyOrderType type,
                                UUID carId, UUID carModelId, Set<UUID> partIds) {
        AssemblyOrder order = new AssemblyOrder(UUID.randomUUID(), sourceOrderId, type, carId, carModelId, partIds);
        return repository.save(order);
    }

    @Override
    public AssemblyOrder getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AssemblyOrder not found: " + id));
    }

    @Override
    public List<AssemblyOrder> getAll() {
        return repository.findAll();
    }

    @Override
    @Transactional
    public AssemblyOrder updateStatus(UUID id, AssemblyOrderStatus status) {
        AssemblyOrder order = getById(id);
        order.changeStatus(status);
        return repository.save(order);
    }

    @Override
    @Transactional
    public AssemblyOrder assignTo(UUID id, UUID assigneeId) {
        AssemblyOrder order = getById(id);
        order.assignTo(assigneeId);
        return repository.save(order);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        getById(id);
        repository.deleteById(id);
    }
}
