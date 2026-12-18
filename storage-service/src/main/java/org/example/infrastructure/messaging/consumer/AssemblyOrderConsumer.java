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
import org.example.infrastructure.persistence.entity.outbox.AssemblyResultRow;
import org.example.infrastructure.repository.jpa.outbox.AssemblyResultDao;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AssemblyOrderConsumer {

    private final AssemblyOrderRepository assemblyOrderRepository;
    private final CarRepository carRepository;
    private final CarModelRepository carModelRepository;
    private final AssemblyResultDao results;
    private final ObjectMapper objectMapper;

    @Transactional
    @SneakyThrows
    @KafkaListener(topics = "order.sent-for-approval", groupId = "storage-service")
    public void handle(@Payload String rawPayload) {
        OrderSentForApprovalEvent event = objectMapper.readValue(rawPayload, OrderSentForApprovalEvent.class);

        log.info("Received order for approval: orderId={} type={} traceId={}",
                event.orderId(), event.orderType(), event.traceId());

        if (results.existsById(event.orderId()) ||
                assemblyOrderRepository.findBySourceOrderId(event.orderId()).isPresent()) {
            return;
        }

        AssemblyOrderType type = AssemblyOrderType.valueOf(event.orderType());
        if (type == AssemblyOrderType.STOCK) {
            if (event.carId() == null || carRepository.findById(event.carId()).isEmpty()) {
                recordResult(event, false, "Car not found in storage: " + event.carId());
                return;
            }
        } else if (event.carModelId() == null || carModelRepository.findById(event.carModelId()).isEmpty()) {
            recordResult(event, false, "CarModel not found in storage: " + event.carModelId());
            return;
        }

        assemblyOrderRepository.save(new AssemblyOrder(
                UUID.randomUUID(), event.orderId(), type, event.carId(), event.carModelId(), Set.of()));
        recordResult(event, true, "Assembly order created");
    }

    private void recordResult(OrderSentForApprovalEvent event, boolean approved, String reason) {
        results.save(new AssemblyResultRow(new OrderAssemblyResultEvent(
                event.orderId(), event.orderType(), approved, reason, event.traceId())));
    }
}
