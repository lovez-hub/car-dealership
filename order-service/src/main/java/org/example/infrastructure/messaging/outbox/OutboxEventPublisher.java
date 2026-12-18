package org.example.infrastructure.messaging.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.infrastructure.repository.jpa.outbox.OutboxEventDao;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxEventPublisher {

    private static final String TOPIC_ORDER_SENT_FOR_APPROVAL = "order.sent-for-approval";

    private final OutboxEventDao outboxEventDao;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishPendingEvents() {
        for (var event : outboxEventDao.lockPending()) {
            try {
                kafkaTemplate.send(TOPIC_ORDER_SENT_FOR_APPROVAL,
                                event.getAggregateId().toString(), event.getPayload())
                        .get(10, TimeUnit.SECONDS);
                event.setProcessedAt(Instant.now());
                log.info("Published outbox event {} traceId={}", event.getId(), event.getTraceId());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | TimeoutException e) {
                log.warn("Outbox event pending id={}", event.getId(), e);
                return;
            }
        }
    }
}
