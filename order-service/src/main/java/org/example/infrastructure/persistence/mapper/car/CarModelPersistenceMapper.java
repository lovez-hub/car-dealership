package org.example.infrastructure.persistence.mapper.car;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.car.CarModel;
import org.example.infrastructure.persistence.entity.car.CarModelJpaEntity;
import org.example.infrastructure.persistence.mapper.EmbeddableMapper;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class CarModelPersistenceMapper {

    private final ModelMapper modelMapper;
    private final EmbeddableMapper embeddableMapper;

    public CarModel toDomain(CarModelJpaEntity entity) {
        return new CarModel(
                entity.getId(),
                entity.getBrand(),
                entity.getName(),
                embeddableMapper.toDomain(entity.getPrice()),
                new HashSet<>(entity.getRequiredNodes())
        );
    }

    public CarModelJpaEntity toEntity(CarModel domain) {
        CarModelJpaEntity entity = modelMapper.map(domain, CarModelJpaEntity.class);
        entity.setPrice(embeddableMapper.toEmbeddable(domain.getPrice()));
        entity.setRequiredNodes(new HashSet<>(domain.getRequiredNodes()));
        return entity;
    }
}
