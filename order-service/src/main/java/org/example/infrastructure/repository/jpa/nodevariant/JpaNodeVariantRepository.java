package org.example.infrastructure.repository.jpa.nodevariant;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.configurator.NodeVariant;
import org.example.domain.repository.NodeVariantRepository;
import org.example.infrastructure.persistence.mapper.configurator.NodeVariantPersistenceMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaNodeVariantRepository implements NodeVariantRepository {

    private final NodeVariantDao nodeVariantDao;
    private final NodeVariantPersistenceMapper mapper;

    @Override
    public void save(NodeVariant variant) {
        nodeVariantDao.save(mapper.toEntity(variant));
    }

    @Override
    public Optional<NodeVariant> findById(UUID id) {
        return nodeVariantDao.findByIdAndRemovedFalse(id).map(mapper::toDomain);
    }

    @Override
    public List<NodeVariant> findAll() {
        return nodeVariantDao.findAllByRemovedFalse().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<NodeVariant> findByNodeType(NodeType nodeType) {
        return nodeVariantDao.findByNodeTypeAndRemovedFalse(nodeType).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<NodeVariant> findCompatibleWithModel(UUID carModelId) {
        return nodeVariantDao.findByCompatibleModelIdsContainingAndRemovedFalse(carModelId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        nodeVariantDao.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            nodeVariantDao.save(entity);
        });
    }
}
