package org.example.application.service.order;

import lombok.RequiredArgsConstructor;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.exceptions.UserIdentityNotSyncedException;
import org.example.domain.model.order.StockOrder;
import org.example.domain.model.order.StockOrderStatus;
import org.example.domain.model.user.User;
import org.example.domain.repository.StockOrderRepository;
import org.example.application.service.security.CurrentUserProvider;
import org.example.infrastructure.messaging.event.OrderSentForApprovalEvent;
import org.example.infrastructure.messaging.outbox.OutboxEventSaver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefaultStockOrderService implements StockOrderService {
    private final StockOrderRepository stockOrderRepository;
    private final ManagerSelector managerSelector;
    private final CurrentUserProvider securityService;
    private final OutboxEventSaver outboxEventSaver;

    @Override
    @Transactional
    public StockOrder createOrder(UUID carId) {
        User client = securityService.getCurrentUser()
                .orElseThrow(() -> new UserIdentityNotSyncedException("Authenticated user is not registered in the system"));
        User manager = managerSelector.assignManager();
        StockOrder order = new StockOrder(UUID.randomUUID(), client, manager, carId);
        stockOrderRepository.save(order);
        return order;
    }

    @Override
    @Transactional
    public void changeOrderStatus(UUID orderId, StockOrderStatus newStatus) {
        StockOrder order = getForUpdate(orderId);
        if (newStatus == StockOrderStatus.PAID && order.getStatus() == StockOrderStatus.PAID) {
            return;
        }
        order.changeStatus(newStatus);
        stockOrderRepository.save(order);

        if (newStatus == StockOrderStatus.PAID) {
            String traceId = UUID.randomUUID().toString();
            outboxEventSaver.save(
                    order.getId(),
                    "OrderSentForApproval",
                    new OrderSentForApprovalEvent(order.getId(), "STOCK", order.getCarId(), null, traceId),
                    traceId
            );
        }
    }

    @Override
    @Transactional
    public void cancelOrder(UUID orderId) {
        StockOrder order = getForUpdate(orderId);
        order.changeStatus(StockOrderStatus.CANCELLED);
        stockOrderRepository.save(order);
    }

    private StockOrder getForUpdate(UUID id) {
        return stockOrderRepository.findForUpdate(id)
                .orElseThrow(() -> new EntityNotFoundException("Stock order not found: " + id));
    }

    @Override
    public StockOrder getOrderById(UUID id) {
        return stockOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Stock order not found: " + id));
    }

    @Override
    public List<StockOrder> getAllOrders() {
        if (securityService.hasRole("MANAGER") || securityService.hasRole("ADMIN")) {
            return stockOrderRepository.findAll();
        }
        User current = securityService.getCurrentUser()
                .orElseThrow(() -> new UserIdentityNotSyncedException("Authenticated user is not registered in the system"));
        return stockOrderRepository.findByClientId(current.getId());
    }
}
