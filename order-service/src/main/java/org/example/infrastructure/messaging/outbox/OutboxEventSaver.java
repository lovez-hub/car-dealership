package org.example.infrastructure.messaging.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.example.infrastructure.persistence.entity.outbox.OutboxEventJpaEntity;
import org.example.infrastructure.repository.jpa.outbox.OutboxEventDao;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OutboxEventSaver {

    private final OutboxEventDao dao;
    private final ObjectMapper objectMapper;

    @SneakyThrows
    public void save(UUID aggregateId, String eventType, Object payload, String traceId) {
        OutboxEventJpaEntity entity = new OutboxEventJpaEntity();
        entity.setAggregateId(aggregateId);
        entity.setEventType(eventType);
        entity.setPayload(objectMapper.writeValueAsString(payload));
        entity.setTraceId(traceId);
        dao.save(entity);
    }
}
