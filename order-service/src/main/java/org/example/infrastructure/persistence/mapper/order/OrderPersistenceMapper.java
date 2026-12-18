package org.example.infrastructure.persistence.mapper.order;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.order.CustomOrder;
import org.example.domain.model.order.StockOrder;
import org.example.infrastructure.persistence.entity.car.CarModelJpaEntity;
import org.example.infrastructure.persistence.entity.configurator.CarConfigurationJpaEntity;
import org.example.infrastructure.persistence.entity.order.CustomOrderJpaEntity;
import org.example.infrastructure.persistence.entity.order.StockOrderJpaEntity;
import org.example.infrastructure.persistence.entity.user.UserJpaEntity;
import org.example.infrastructure.persistence.mapper.car.CarModelPersistenceMapper;
import org.example.infrastructure.persistence.mapper.configurator.ConfigurationPersistenceMapper;
import org.example.infrastructure.persistence.mapper.user.UserPersistenceMapper;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderPersistenceMapper {

    private final ModelMapper modelMapper;
    private final UserPersistenceMapper userMapper;
    private final CarModelPersistenceMapper carModelMapper;
    private final ConfigurationPersistenceMapper configurationMapper;

    public StockOrder toDomain(StockOrderJpaEntity entity) {
        return new StockOrder(
                entity.getId(),
                userMapper.toDomain(entity.getClient()),
                userMapper.toDomain(entity.getManager()),
                entity.getCarId(),
                entity.getCreatedAt().atOffset(java.time.ZoneOffset.UTC),
                entity.getStatus()
        );
    }

    public StockOrderJpaEntity toEntity(StockOrder domain, UserJpaEntity client, UserJpaEntity manager) {
        StockOrderJpaEntity entity = new StockOrderJpaEntity();
        entity.setId(domain.getId());
        entity.setClient(client);
        entity.setManager(manager);
        entity.setCarId(domain.getCarId());
        entity.setStatus(domain.getStatus());
        entity.setCreatedAt(domain.getCreatedAt().toInstant());
        return entity;
    }

    public CustomOrder toDomain(CustomOrderJpaEntity entity) {
        return new CustomOrder(
                entity.getId(),
                userMapper.toDomain(entity.getClient()),
                userMapper.toDomain(entity.getManager()),
                carModelMapper.toDomain(entity.getCarModel()),
                configurationMapper.toDomain(entity.getConfiguration()),
                entity.getCreatedAt().atOffset(java.time.ZoneOffset.UTC),
                entity.getStatus()
        );
    }

    public CustomOrderJpaEntity toEntity(
            CustomOrder domain,
            UserJpaEntity client,
            UserJpaEntity manager,
            CarModelJpaEntity carModel,
            CarConfigurationJpaEntity configuration
    ) {
        CustomOrderJpaEntity entity = modelMapper.map(domain, CustomOrderJpaEntity.class);
        entity.setClient(client);
        entity.setManager(manager);
        entity.setCarModel(carModel);
        entity.setConfiguration(configuration);
        entity.setStatus(domain.getStatus());
        entity.setCreatedAt(domain.getCreatedAt().toInstant());
        return entity;
    }
}
