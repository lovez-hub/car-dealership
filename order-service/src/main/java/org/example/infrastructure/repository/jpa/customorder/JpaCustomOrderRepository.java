package org.example.infrastructure.repository.jpa.customorder;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.order.CustomOrder;
import org.example.domain.repository.CustomOrderRepository;
import org.example.infrastructure.persistence.entity.configurator.NodeVariantJpaEntity;
import org.example.infrastructure.persistence.mapper.configurator.ConfigurationPersistenceMapper;
import org.example.infrastructure.persistence.mapper.order.OrderPersistenceMapper;
import org.example.infrastructure.repository.jpa.carmodel.CarModelDao;
import org.example.infrastructure.repository.jpa.configuration.CarConfigurationDao;
import org.example.infrastructure.repository.jpa.nodevariant.NodeVariantDao;
import org.example.infrastructure.repository.jpa.user.UserDao;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaCustomOrderRepository implements CustomOrderRepository {

    private final CustomOrderDao customOrderDao;
    private final UserDao userDao;
    private final CarModelDao carModelDao;
    private final CarConfigurationDao configurationDao;
    private final NodeVariantDao nodeVariantDao;
    private final OrderPersistenceMapper orderMapper;
    private final ConfigurationPersistenceMapper configurationMapper;

    @Override
    public void save(CustomOrder order) {
        var carModelEntity = carModelDao.findByIdAndRemovedFalse(order.getCarModel().getId()).orElseThrow();
        var selectedNodeEntities = new HashMap<NodeType, NodeVariantJpaEntity>();
        order.getConfiguration().getSelectedNodes().forEach((type, variant) ->
                selectedNodeEntities.put(type, nodeVariantDao.findByIdAndRemovedFalse(variant.getId()).orElseThrow()));
        var configurationEntity = configurationMapper.toEntity(order.getConfiguration(), carModelEntity, selectedNodeEntities);
        configurationDao.save(configurationEntity);

        customOrderDao.save(orderMapper.toEntity(
                order,
                userDao.findByIdAndRemovedFalse(order.getClient().getId()).orElseThrow(),
                userDao.findByIdAndRemovedFalse(order.getManager().getId()).orElseThrow(),
                carModelEntity,
                configurationEntity
        ));
    }

    @Override
    public Optional<CustomOrder> findById(UUID id) {
        return customOrderDao.findByIdAndRemovedFalse(id).map(orderMapper::toDomain);
    }

    @Override
    public Optional<CustomOrder> findForUpdate(UUID id) {
        return customOrderDao.findForUpdate(id).map(orderMapper::toDomain);
    }

    @Override
    public List<CustomOrder> findAll() {
        return customOrderDao.findAllByRemovedFalse().stream().map(orderMapper::toDomain).toList();
    }

    @Override
    public List<CustomOrder> findByClientId(UUID clientId) {
        return customOrderDao.findAllByClient_IdAndRemovedFalse(clientId).stream().map(orderMapper::toDomain).toList();
    }

    @Override
    public Optional<UUID> findClientIdById(UUID id) {
        return customOrderDao.findClientIdById(id);
    }
}
