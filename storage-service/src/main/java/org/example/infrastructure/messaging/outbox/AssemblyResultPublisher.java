package org.example.infrastructure.messaging.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.infrastructure.messaging.event.OrderAssemblyResultEvent;
import org.example.infrastructure.repository.jpa.outbox.AssemblyResultDao;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
@RequiredArgsConstructor
public class AssemblyResultPublisher {
    private final AssemblyResultDao results;
    private final KafkaTemplate<String, OrderAssemblyResultEvent> kafkaTemplate;

    @Scheduled(fixedDelayString = "${outbox.delay-ms:1000}")
    @Transactional
    public void publishPendingResults() {
        for (var row : results.lockPending()) {
            try {
                kafkaTemplate.send("order.assembly-result", row.getOrderId().toString(), row.getPayload())
                        .get(10, TimeUnit.SECONDS);
                row.markPublished();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | TimeoutException e) {
                log.warn("Assembly result pending for orderId={}", row.getOrderId(), e);
                return;
            }
        }
    }
}
