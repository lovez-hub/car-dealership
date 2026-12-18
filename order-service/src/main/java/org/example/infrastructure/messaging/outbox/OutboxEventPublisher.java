package org.example.infrastructure.messaging.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.infrastructure.persistence.entity.outbox.OutboxEventJpaEntity;
import org.example.infrastructure.repository.jpa.outbox.OutboxEventDao;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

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
        List<OutboxEventJpaEntity> pending = outboxEventDao
                .findTop100ByProcessedAtIsNullOrderByCreatedAtAsc();

        for (OutboxEventJpaEntity event : pending) {
            try {
                kafkaTemplate.send(TOPIC_ORDER_SENT_FOR_APPROVAL,
                        event.getAggregateId().toString(),
                        event.getPayload());
                event.setProcessedAt(Instant.now());
                outboxEventDao.save(event);
                log.info("Published outbox event {} traceId={}", event.getId(), event.getTraceId());
            } catch (Exception e) {
                log.error("Failed to publish outbox event {}: {}", event.getId(), e.getMessage());
            }
        }
    }
}
