package org.example.infrastructure.persistence.mapper.configurator;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.configurator.NodeVariant;
import org.example.infrastructure.persistence.entity.configurator.NodeVariantJpaEntity;
import org.example.infrastructure.persistence.mapper.EmbeddableMapper;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class NodeVariantPersistenceMapper {

    private final ModelMapper modelMapper;
    private final EmbeddableMapper embeddableMapper;

    public NodeVariant toDomain(NodeVariantJpaEntity entity) {
        return new NodeVariant(
                entity.getId(),
                entity.getName(),
                entity.getNodeType(),
                embeddableMapper.toDomain(entity.getSurcharge()),
                entity.isDefaultOption(),
                new HashSet<>(entity.getCompatibleModelIds())
        );
    }

    public NodeVariantJpaEntity toEntity(NodeVariant domain) {
        NodeVariantJpaEntity entity = modelMapper.map(domain, NodeVariantJpaEntity.class);
        entity.setDefaultOption(domain.isDefault());
        entity.setSurcharge(embeddableMapper.toEmbeddable(domain.getSurcharge()));
        entity.setCompatibleModelIds(new HashSet<>(domain.getCompatibleModelIds()));
        return entity;
    }
}
