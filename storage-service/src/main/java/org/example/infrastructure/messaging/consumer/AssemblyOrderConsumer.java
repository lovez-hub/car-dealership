package org.example.infrastructure.messaging.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.model.assembly.AssemblyOrder;
import org.example.domain.model.assembly.AssemblyOrderType;
import org.example.domain.repository.AssemblyOrderRepository;
import org.example.domain.repository.CarModelRepository;
import org.example.domain.repository.CarRepository;
import org.example.infrastructure.messaging.event.OrderAssemblyResultEvent;
import org.example.infrastructure.messaging.event.OrderSentForApprovalEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AssemblyOrderConsumer {

    private static final String RESULT_TOPIC = "order.assembly-result";

    private final AssemblyOrderRepository assemblyOrderRepository;
    private final CarRepository carRepository;
    private final CarModelRepository carModelRepository;
    private final KafkaTemplate<String, OrderAssemblyResultEvent> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Transactional
    @SneakyThrows
    @KafkaListener(topics = "order.sent-for-approval", groupId = "storage-service")
    public void handle(@Payload String rawPayload) {
        OrderSentForApprovalEvent event = objectMapper.readValue(rawPayload, OrderSentForApprovalEvent.class);

        log.info("Received order for approval: orderId={} type={} traceId={}",
                event.orderId(), event.orderType(), event.traceId());

        if (assemblyOrderRepository.findBySourceOrderId(event.orderId()).isPresent()) {
            log.warn("Duplicate event for orderId={}, skipping", event.orderId());
            return;
        }

        try {
            AssemblyOrderType type = AssemblyOrderType.valueOf(event.orderType());

            if (type == AssemblyOrderType.STOCK) {
                if (event.carId() == null || carRepository.findById(event.carId()).isEmpty()) {
                    log.warn("Car not found in storage for orderId={} carId={}", event.orderId(), event.carId());
                    reject(event, "Car not found in storage: " + event.carId());
                    return;
                }
            } else {
                if (event.carModelId() == null || carModelRepository.findById(event.carModelId()).isEmpty()) {
                    log.warn("CarModel not found in storage for orderId={} carModelId={}", event.orderId(), event.carModelId());
                    reject(event, "CarModel not found in storage: " + event.carModelId());
                    return;
                }
            }

            AssemblyOrder order = new AssemblyOrder(
                    UUID.randomUUID(),
                    event.orderId(),
                    type,
                    event.carId(),
                    event.carModelId(),
                    Set.of()
            );
            assemblyOrderRepository.save(order);

            kafkaTemplate.send(RESULT_TOPIC, event.orderId().toString(),
                    new OrderAssemblyResultEvent(event.orderId(), event.orderType(), true, "Assembly order created", event.traceId()));
            log.info("Assembly order created and result published for orderId={}", event.orderId());

        } catch (Exception e) {
            log.error("Failed to process order for approval orderId={}: {}", event.orderId(), e.getMessage());
            reject(event, e.getMessage());
        }
    }

    private void reject(OrderSentForApprovalEvent event, String reason) {
        kafkaTemplate.send(RESULT_TOPIC, event.orderId().toString(),
                new OrderAssemblyResultEvent(event.orderId(), event.orderType(), false, reason, event.traceId()));
    }
}
