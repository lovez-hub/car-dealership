package org.example.application.service.order;

import org.example.domain.model.order.StockOrder;
import org.example.domain.model.order.StockOrderStatus;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

public interface StockOrderService {

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    StockOrder createOrder(UUID carId);

    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN') or hasRole('WAREHOUSE_ADMIN')")
    void changeOrderStatus(UUID orderId, StockOrderStatus newStatus);

    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @securityService.isStockOrderOwner(#orderId))")
    void cancelOrder(UUID orderId);

    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('ADMIN')")
    @PostAuthorize("hasRole('MANAGER') or hasRole('ADMIN') or @securityService.isOwner(returnObject.client.id)")
    StockOrder getOrderById(UUID id);

    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('ADMIN')")
    List<StockOrder> getAllOrders();
}
