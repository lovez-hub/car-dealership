package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.domain.model.car.BodyType;
import org.example.domain.model.car.Car;
import org.example.domain.model.car.CarModel;
import org.example.domain.model.car.Color;
import org.example.domain.model.car.DriveType;
import org.example.domain.model.car.FuelType;
import org.example.domain.model.car.TransmissionType;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.valueobject.EngineSpec;
import org.example.domain.model.valueobject.Money;
import org.example.domain.repository.CarModelRepository;
import org.example.domain.repository.CarRepository;
import org.example.infrastructure.messaging.consumer.AssemblyOrderConsumer;
import org.example.infrastructure.messaging.event.OrderAssemblyResultEvent;
import org.example.infrastructure.messaging.event.OrderSentForApprovalEvent;
import org.example.infrastructure.repository.jpa.assembly.AssemblyOrderDao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@Import(AssemblyOrderConsumerIT.TestResultConsumer.class)
class AssemblyOrderConsumerIT extends BaseIT {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AssemblyOrderDao assemblyOrderDao;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private CarModelRepository carModelRepository;

    @Autowired
    private TestResultConsumer testResultConsumer;

    @Test
    void consumer_createsAssemblyOrderAndPublishesResult() throws Exception {
        UUID orderId = UUID.randomUUID();
        Car car = seedCar();
        OrderSentForApprovalEvent event = new OrderSentForApprovalEvent(
                orderId, "STOCK", car.getId(), null, UUID.randomUUID().toString()
        );
        String payload = objectMapper.writeValueAsString(event);

        kafkaTemplate.send("order.sent-for-approval", orderId.toString(), payload);

        OrderAssemblyResultEvent result = testResultConsumer.records.poll(15, TimeUnit.SECONDS);

        assertThat(result).isNotNull();
        assertThat(result.orderId()).isEqualTo(orderId);
        assertThat(result.orderType()).isEqualTo("STOCK");
        assertThat(result.approved()).isTrue();

        assertThat(assemblyOrderDao.findBySourceOrderId(orderId)).isPresent();
    }

    @Test
    void consumer_duplicateEvent_isIgnored() throws Exception {
        UUID orderId = UUID.randomUUID();
        CarModel carModel = seedModel();
        OrderSentForApprovalEvent event = new OrderSentForApprovalEvent(
                orderId, "CUSTOM", null, carModel.getId(), UUID.randomUUID().toString()
        );
        String payload = objectMapper.writeValueAsString(event);

        kafkaTemplate.send("order.sent-for-approval", orderId.toString(), payload);
        OrderAssemblyResultEvent first = testResultConsumer.records.poll(15, TimeUnit.SECONDS);
        assertThat(first).isNotNull();

        kafkaTemplate.send("order.sent-for-approval", orderId.toString(), payload);
        OrderAssemblyResultEvent second = testResultConsumer.records.poll(3, TimeUnit.SECONDS);
        assertThat(second).isNull();

        assertThat(assemblyOrderDao.findBySourceOrderId(orderId)).isPresent();
    }

    @Autowired
    private AssemblyOrderConsumer consumer;

    @Autowired
    private TransactionTemplate transactions;

    @Test
    void rolledBackAssemblyDoesNotPublishAndRetryCanSucceed() throws Exception {
        UUID id = UUID.randomUUID();
        var event = new OrderSentForApprovalEvent(id, "STOCK", seedCar().getId(), null, "rollback");
        String payload = objectMapper.writeValueAsString(event);

        transactions.executeWithoutResult(status -> {
            consumer.handle(payload);
            status.setRollbackOnly();
        });

        assertThat(assemblyOrderDao.findBySourceOrderId(id)).isEmpty();
        assertThat(testResultConsumer.records.poll(2, TimeUnit.SECONDS)).isNull();
        consumer.handle(payload);
        var result = testResultConsumer.records.poll(15, TimeUnit.SECONDS);
        assertThat(result).isNotNull();
        assertThat(result.orderId()).isEqualTo(id);
        assertThat(result.approved()).isTrue();
        assertThat(assemblyOrderDao.findBySourceOrderId(id)).isPresent();
    }

    @Test
    void rejectedOrderIsDeduplicatedAcrossRetries() throws Exception {
        UUID id = UUID.randomUUID();
        var event = new OrderSentForApprovalEvent(id, "STOCK", UUID.randomUUID(), null, "missing");
        String payload = objectMapper.writeValueAsString(event);

        consumer.handle(payload);
        consumer.handle(payload);

        var result = testResultConsumer.records.poll(15, TimeUnit.SECONDS);
        assertThat(result).isNotNull();
        assertThat(result.orderId()).isEqualTo(id);
        assertThat(result.approved()).isFalse();
        assertThat(testResultConsumer.records.poll(2, TimeUnit.SECONDS)).isNull();
        assertThat(assemblyOrderDao.findBySourceOrderId(id)).isEmpty();
    }

    private CarModel seedModel() {
        CarModel model = new CarModel(UUID.randomUUID(), "Toyota", "Camry",
                new Money(new BigDecimal("30000")), java.util.Set.of(NodeType.TRANSMISSION));
        carModelRepository.save(model);
        return model;
    }

    private Car seedCar() {
        CarModel model = seedModel();
        Car car = new Car(UUID.randomUUID(), model, Color.BLACK, BodyType.SEDAN,
                TransmissionType.AUTOMATIC, DriveType.FRONT,
                new EngineSpec(150, 2.0, FuelType.PETROL),
                new Money(new BigDecimal("31000")));
        carRepository.save(car);
        return car;
    }

    @Component
    static class TestResultConsumer {
        final BlockingQueue<OrderAssemblyResultEvent> records = new LinkedBlockingQueue<>();

        @KafkaListener(topics = "order.assembly-result", groupId = "test-it-result-group")
        void consume(OrderAssemblyResultEvent record) {
            records.add(record);
        }
    }
}
