package org.example.infrastructure.messaging.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.model.order.CustomOrderStatus;
import org.example.domain.model.order.StockOrderStatus;
import org.example.domain.repository.CustomOrderRepository;
import org.example.domain.repository.StockOrderRepository;
import org.example.infrastructure.messaging.event.OrderAssemblyResultEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class AssemblyResultConsumer {
    private final StockOrderRepository stockOrders;
    private final CustomOrderRepository customOrders;

    @Transactional
    @KafkaListener(topics = "order.assembly-result", groupId = "order-service")
    public void handle(@Payload OrderAssemblyResultEvent event) {
        if (!event.approved()) {
            log.warn("Assembly rejected, manual review required for orderId={} traceId={}",
                    event.orderId(), event.traceId());
            return;
        }

        var id = event.orderId();
        switch (event.orderType()) {
            case "STOCK" -> {
                var order = stockOrders.findForUpdate(id)
                        .orElseThrow(() -> new EntityNotFoundException("Stock order not found: " + id));
                if (order.getStatus() == StockOrderStatus.PAID) {
                    order.changeStatus(StockOrderStatus.CAR_READY);
                    stockOrders.save(order);
                }
            }
            case "CUSTOM" -> {
                var order = customOrders.findForUpdate(id)
                        .orElseThrow(() -> new EntityNotFoundException("Custom order not found: " + id));
                if (order.getStatus() == CustomOrderStatus.PAID) {
                    order.changeStatus(CustomOrderStatus.AWAITING_DELIVERY);
                    customOrders.save(order);
                }
            }
            default -> throw new IllegalArgumentException("Invalid order type");
        }
    }
}
