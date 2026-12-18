package org.example.infrastructure.repository.jpa.stockorder;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.order.StockOrder;
import org.example.domain.repository.StockOrderRepository;
import org.example.infrastructure.persistence.mapper.order.OrderPersistenceMapper;
import org.example.infrastructure.repository.jpa.user.UserDao;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaStockOrderRepository implements StockOrderRepository {

    private final StockOrderDao stockOrderDao;
    private final UserDao userDao;
    private final OrderPersistenceMapper mapper;

    @Override
    public void save(StockOrder order) {
        stockOrderDao.save(mapper.toEntity(
                order,
                userDao.findByIdAndRemovedFalse(order.getClient().getId()).orElseThrow(),
                userDao.findByIdAndRemovedFalse(order.getManager().getId()).orElseThrow()
        ));
    }

    @Override
    public Optional<StockOrder> findById(UUID id) {
        return stockOrderDao.findByIdAndRemovedFalse(id).map(mapper::toDomain);
    }

    @Override
    public Optional<StockOrder> findForUpdate(UUID id) {
        return stockOrderDao.findForUpdate(id).map(mapper::toDomain);
    }

    @Override
    public List<StockOrder> findAll() {
        return stockOrderDao.findAllByRemovedFalse().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<StockOrder> findByClientId(UUID clientId) {
        return stockOrderDao.findAllByClient_IdAndRemovedFalse(clientId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<UUID> findClientIdById(UUID id) {
        return stockOrderDao.findClientIdById(id);
    }
}
