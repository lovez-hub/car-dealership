package org.example;

import org.example.infrastructure.messaging.outbox.OutboxEventPublisher;
import org.example.infrastructure.persistence.entity.outbox.OutboxEventJpaEntity;
import org.example.infrastructure.repository.jpa.outbox.OutboxEventDao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutboxEventPublisherTest {
    @Mock
    OutboxEventDao dao;

    @Mock
    KafkaTemplate<String, String> kafka;

    @Test
    void leavesFailedSendPendingUntilRetryIsAcknowledged() {
        var event = new OutboxEventJpaEntity();
        event.setAggregateId(UUID.randomUUID());
        event.setPayload("{}");
        when(dao.lockPending()).thenReturn(List.of(event));
        when(kafka.send("order.sent-for-approval", event.getAggregateId().toString(), "{}"))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker unavailable")))
                .thenReturn(CompletableFuture.completedFuture(null));

        var publisher = new OutboxEventPublisher(dao, kafka);
        publisher.publishPendingEvents();
        assertThat(event.getProcessedAt()).isNull();
        publisher.publishPendingEvents();
        assertThat(event.getProcessedAt()).isNotNull();
    }
}
