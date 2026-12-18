package org.example.infrastructure.persistence.mapper.part;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.part.Part;
import org.example.infrastructure.persistence.entity.part.PartJpaEntity;
import org.example.infrastructure.persistence.mapper.EmbeddableMapper;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class PartPersistenceMapper {

    private final ModelMapper modelMapper;
    private final EmbeddableMapper embeddableMapper;

    public Part toDomain(PartJpaEntity entity) {
        return new Part(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                embeddableMapper.toDomain(entity.getPrice()),
                entity.getQuantity(),
                new HashSet<>(entity.getCompatibleCarModelIds())
        );
    }

    public PartJpaEntity toEntity(Part domain) {
        PartJpaEntity entity = modelMapper.map(domain, PartJpaEntity.class);
        entity.setPrice(embeddableMapper.toEmbeddable(domain.getPrice()));
        entity.setCompatibleCarModelIds(new HashSet<>(domain.getCompatibleCarModelIds()));
        return entity;
    }
}
