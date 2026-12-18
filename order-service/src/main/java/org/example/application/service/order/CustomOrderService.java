package org.example.application.service.order;

import org.example.domain.model.configurator.CarConfiguration;
import org.example.domain.model.order.CustomOrder;
import org.example.domain.model.order.CustomOrderStatus;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

public interface CustomOrderService {

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    CustomOrder createOrder(UUID carModelId, CarConfiguration configuration);

    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN') or hasRole('WAREHOUSE_ADMIN')")
    void changeOrderStatus(UUID orderId, CustomOrderStatus newStatus);

    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @securityService.isCustomOrderOwner(#orderId))")
    void cancelOrder(UUID orderId);

    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('ADMIN')")
    @PostAuthorize("hasRole('MANAGER') or hasRole('ADMIN') or @securityService.isOwner(returnObject.client.id)")
    CustomOrder getOrderById(UUID id);

    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('ADMIN')")
    List<CustomOrder> getAllOrders();
}
