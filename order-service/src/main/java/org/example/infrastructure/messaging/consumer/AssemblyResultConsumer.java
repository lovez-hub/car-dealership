package org.example.infrastructure.messaging.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.service.order.CustomOrderService;
import org.example.application.service.order.StockOrderService;
import org.example.domain.model.order.CustomOrderStatus;
import org.example.domain.model.order.StockOrderStatus;
import org.example.infrastructure.messaging.event.OrderAssemblyResultEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AssemblyResultConsumer {

    private final StockOrderService stockOrderService;
    private final CustomOrderService customOrderService;

    @KafkaListener(topics = "order.assembly-result", groupId = "order-service")
    public void handle(@Payload OrderAssemblyResultEvent event) {
        log.info("Received assembly result for orderId={} approved={} traceId={}",
                event.orderId(), event.approved(), event.traceId());

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("kafka-system", null,
                List.of(new SimpleGrantedAuthority("ROLE_MANAGER"),
                        new SimpleGrantedAuthority("ROLE_ADMIN")))
        );
        try {
            if ("STOCK".equals(event.orderType())) {
                StockOrderStatus next = event.approved()
                        ? StockOrderStatus.CAR_READY
                        : StockOrderStatus.CANCELLED;
                stockOrderService.changeOrderStatus(event.orderId(), next);
            } else {
                if (event.approved()) {
                    customOrderService.changeOrderStatus(event.orderId(), CustomOrderStatus.AWAITING_DELIVERY);
                } else {
                    log.warn("Assembly rejected for custom orderId={}, manual intervention required", event.orderId());
                }
            }
        } catch (Exception e) {
            log.error("Failed to process assembly result for orderId={}: {}", event.orderId(), e.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
