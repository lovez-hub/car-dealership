package org.example;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.example.infrastructure.messaging.outbox.OutboxEventSaver;
import org.example.infrastructure.messaging.event.OrderSentForApprovalEvent;
import org.example.infrastructure.repository.jpa.outbox.OutboxEventDao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@Import(OutboxPatternIT.TestKafkaConsumer.class)
class OutboxPatternIT extends BaseIT {

    @Autowired
    private OutboxEventSaver outboxEventSaver;

    @Autowired
    private OutboxEventDao outboxEventDao;

    @Autowired
    private TestKafkaConsumer testConsumer;

    @Test
    void outboxPublisher_savesEventAndPublishesToKafka() throws InterruptedException {
        UUID orderId = UUID.randomUUID();
        OrderSentForApprovalEvent event = new OrderSentForApprovalEvent(
                orderId, "STOCK", UUID.randomUUID(), null, UUID.randomUUID().toString()
        );

        outboxEventSaver.save(orderId, "ORDER_SENT_FOR_APPROVAL", event, "trace-1");

        assertThat(outboxEventDao.findAll()).extracting("aggregateId").contains(orderId);

        ConsumerRecord<String, String> record = testConsumer.records.poll(15, TimeUnit.SECONDS);

        assertThat(record).isNotNull();
        assertThat(record.key()).isEqualTo(orderId.toString());
        assertThat(record.value()).contains(orderId.toString());
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() ->
                assertThat(outboxEventDao.findTop100ByProcessedAtIsNullOrderByCreatedAtAsc()).isEmpty());
    }

    @Component
    static class TestKafkaConsumer {
        final BlockingQueue<ConsumerRecord<String, String>> records = new LinkedBlockingQueue<>();

        @KafkaListener(topics = "order.sent-for-approval", groupId = "test-it-group")
        void consume(ConsumerRecord<String, String> record) {
            records.add(record);
        }
    }
}
