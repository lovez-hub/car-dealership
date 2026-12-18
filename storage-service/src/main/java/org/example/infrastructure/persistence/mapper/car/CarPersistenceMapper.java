package org.example.infrastructure.persistence.mapper.car;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.car.Car;
import org.example.infrastructure.persistence.entity.car.CarJpaEntity;
import org.example.infrastructure.persistence.entity.car.CarModelJpaEntity;
import org.example.infrastructure.persistence.mapper.EmbeddableMapper;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CarPersistenceMapper {

    private final ModelMapper modelMapper;
    private final EmbeddableMapper embeddableMapper;
    private final CarModelPersistenceMapper carModelMapper;

    public Car toDomain(CarJpaEntity entity) {
        Car car = new Car(
                entity.getId(),
                carModelMapper.toDomain(entity.getModel()),
                entity.getColor(),
                entity.getBodyType(),
                entity.getTransmissionType(),
                entity.getDriveType(),
                embeddableMapper.toDomain(entity.getEngineSpec()),
                embeddableMapper.toDomain(entity.getPrice())
        );
        if (!entity.isAvailable()) {
            car.markAsReserved();
        }
        if (entity.isForTestDrive()) {
            car.addToTestDrive();
        }
        return car;
    }

    public CarJpaEntity toEntity(Car domain, CarModelJpaEntity modelEntity) {
        CarJpaEntity entity = modelMapper.map(domain, CarJpaEntity.class);
        entity.setModel(modelEntity);
        entity.setEngineSpec(embeddableMapper.toEmbeddable(domain.getEngineSpec()));
        entity.setPrice(embeddableMapper.toEmbeddable(domain.getPrice()));
        return entity;
    }
}
