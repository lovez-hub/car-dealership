package org.example.infrastructure.repository.jpa.configuration;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.configurator.CarConfiguration;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.repository.CarConfigurationRepository;
import org.example.infrastructure.persistence.entity.configurator.NodeVariantJpaEntity;
import org.example.infrastructure.persistence.mapper.configurator.ConfigurationPersistenceMapper;
import org.example.infrastructure.repository.jpa.carmodel.CarModelDao;
import org.example.infrastructure.repository.jpa.nodevariant.NodeVariantDao;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@RequiredArgsConstructor
public class JpaCarConfigurationRepository implements CarConfigurationRepository {

    private final CarConfigurationDao configurationDao;
    private final CarModelDao carModelDao;
    private final NodeVariantDao nodeVariantDao;
    private final ConfigurationPersistenceMapper mapper;

    @Override
    public void save(CarConfiguration configuration) {
        var carModelEntity = carModelDao.findByIdAndRemovedFalse(configuration.getCarModel().getId()).orElseThrow();
        Map<NodeType, NodeVariantJpaEntity> selectedNodeEntities = new HashMap<>();
        configuration.getSelectedNodes().forEach((type, variant) ->
                selectedNodeEntities.put(type, nodeVariantDao.findByIdAndRemovedFalse(variant.getId()).orElseThrow()));
        configurationDao.save(mapper.toEntity(configuration, carModelEntity, selectedNodeEntities));
    }

    @Override
    public Optional<CarConfiguration> findById(UUID id) {
        return configurationDao.findByIdAndRemovedFalse(id).map(mapper::toDomain);
    }

    @Override
    public List<CarConfiguration> findAll() {
        return configurationDao.findAllByRemovedFalse().stream().map(mapper::toDomain).toList();
    }
}
