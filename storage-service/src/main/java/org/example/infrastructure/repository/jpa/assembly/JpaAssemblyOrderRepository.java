package org.example.infrastructure.repository.jpa.assembly;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.assembly.AssemblyOrder;
import org.example.domain.repository.AssemblyOrderRepository;
import org.example.infrastructure.persistence.entity.assembly.AssemblyOrderJpaEntity;
import org.example.infrastructure.persistence.entity.part.PartJpaEntity;
import org.example.infrastructure.persistence.mapper.assembly.AssemblyOrderPersistenceMapper;
import org.example.infrastructure.repository.jpa.part.PartDao;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class JpaAssemblyOrderRepository implements AssemblyOrderRepository {

    private final AssemblyOrderDao dao;
    private final PartDao partDao;
    private final AssemblyOrderPersistenceMapper mapper;

    @Override
    public AssemblyOrder save(AssemblyOrder order) {
        Set<PartJpaEntity> parts = order.getRequiredPartIds().stream()
                .map(id -> partDao.findById(id).orElseThrow())
                .collect(Collectors.toSet());
        AssemblyOrderJpaEntity entity = mapper.toEntity(order, parts);
        return mapper.toDomain(dao.save(entity));
    }

    @Override
    public Optional<AssemblyOrder> findById(UUID id) {
        return dao.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<AssemblyOrder> findBySourceOrderId(UUID sourceOrderId) {
        return dao.findBySourceOrderId(sourceOrderId).map(mapper::toDomain);
    }

    @Override
    public List<AssemblyOrder> findAll() {
        return dao.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        dao.deleteById(id);
    }
}
