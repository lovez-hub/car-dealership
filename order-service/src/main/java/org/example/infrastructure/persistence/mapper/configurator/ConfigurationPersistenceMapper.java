package org.example.infrastructure.persistence.mapper.configurator;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.configurator.CarConfiguration;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.configurator.NodeVariant;
import org.example.infrastructure.persistence.entity.car.CarModelJpaEntity;
import org.example.infrastructure.persistence.entity.configurator.CarConfigurationJpaEntity;
import org.example.infrastructure.persistence.entity.configurator.NodeVariantJpaEntity;
import org.example.infrastructure.persistence.mapper.car.CarModelPersistenceMapper;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ConfigurationPersistenceMapper {

    private final ModelMapper modelMapper;
    private final CarModelPersistenceMapper carModelMapper;
    private final NodeVariantPersistenceMapper nodeVariantMapper;

    public CarConfiguration toDomain(CarConfigurationJpaEntity entity) {
        Map<NodeType, NodeVariant> selectedNodes = new HashMap<>();
        entity.getSelectedNodes().forEach((type, variantEntity) ->
                selectedNodes.put(type, nodeVariantMapper.toDomain(variantEntity)));
        return new CarConfiguration(entity.getId(), carModelMapper.toDomain(entity.getCarModel()), selectedNodes);
    }

    public CarConfigurationJpaEntity toEntity(
            CarConfiguration domain,
            CarModelJpaEntity carModelEntity,
            Map<NodeType, NodeVariantJpaEntity> selectedNodes
    ) {
        CarConfigurationJpaEntity entity = modelMapper.map(domain, CarConfigurationJpaEntity.class);
        entity.setCarModel(carModelEntity);
        entity.setSelectedNodes(selectedNodes);
        return entity;
    }
}
