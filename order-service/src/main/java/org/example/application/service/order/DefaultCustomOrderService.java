package org.example.application.service.order;

import lombok.RequiredArgsConstructor;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.exceptions.UserIdentityNotSyncedException;
import org.example.domain.model.car.CarModel;
import org.example.domain.model.configurator.CarConfiguration;
import org.example.domain.model.order.CustomOrder;
import org.example.domain.model.order.CustomOrderStatus;
import org.example.domain.model.user.User;
import org.example.domain.repository.CarModelRepository;
import org.example.domain.repository.CustomOrderRepository;
import org.example.application.service.security.CurrentUserProvider;
import org.example.infrastructure.messaging.event.OrderSentForApprovalEvent;
import org.example.infrastructure.messaging.outbox.OutboxEventSaver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefaultCustomOrderService implements CustomOrderService {
    private final CustomOrderRepository customOrderRepository;
    private final CarModelRepository carModelRepository;
    private final ManagerSelector managerSelector;
    private final CurrentUserProvider securityService;
    private final OutboxEventSaver outboxEventSaver;

    @Override
    @Transactional
    public CustomOrder createOrder(UUID carModelId, CarConfiguration configuration) {
        User client = securityService.getCurrentUser()
                .orElseThrow(() -> new UserIdentityNotSyncedException("Authenticated user is not registered in the system"));
        CarModel carModel = carModelRepository.findById(carModelId)
                .orElseThrow(() -> new EntityNotFoundException("Car model not found: " + carModelId));
        User manager = managerSelector.assignManager();
        CustomOrder order = new CustomOrder(UUID.randomUUID(), client, manager, carModel, configuration);
        customOrderRepository.save(order);
        return order;
    }

    @Override
    @Transactional
    public void changeOrderStatus(UUID orderId, CustomOrderStatus newStatus) {
        CustomOrder order = getForUpdate(orderId);
        if (newStatus == CustomOrderStatus.PAID && order.getStatus() == CustomOrderStatus.PAID) {
            return;
        }
        order.changeStatus(newStatus);
        customOrderRepository.save(order);

        if (newStatus == CustomOrderStatus.PAID) {
            String traceId = UUID.randomUUID().toString();
            outboxEventSaver.save(
                    order.getId(),
                    "OrderSentForApproval",
                    new OrderSentForApprovalEvent(order.getId(), "CUSTOM", null, order.getCarModel().getId(), traceId),
                    traceId
            );
        }
    }

    @Override
    @Transactional
    public void cancelOrder(UUID orderId) {
        CustomOrder order = getForUpdate(orderId);
        order.changeStatus(CustomOrderStatus.CANCELLED);
        customOrderRepository.save(order);
    }

    private CustomOrder getForUpdate(UUID id) {
        return customOrderRepository.findForUpdate(id)
                .orElseThrow(() -> new EntityNotFoundException("Custom order not found: " + id));
    }

    @Override
    public CustomOrder getOrderById(UUID id) {
        return customOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Custom order not found: " + id));
    }

    @Override
    public List<CustomOrder> getAllOrders() {
        if (securityService.hasRole("MANAGER") || securityService.hasRole("ADMIN")) {
            return customOrderRepository.findAll();
        }
        User current = securityService.getCurrentUser()
                .orElseThrow(() -> new UserIdentityNotSyncedException("Authenticated user is not registered in the system"));
        return customOrderRepository.findByClientId(current.getId());
    }
}
