package org.example;

import org.example.application.service.order.StockOrderService;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.model.order.CustomOrderStatus;
import org.example.domain.model.order.StockOrderStatus;
import org.example.domain.model.user.Role;
import org.example.infrastructure.messaging.consumer.AssemblyResultConsumer;
import org.example.infrastructure.messaging.event.OrderAssemblyResultEvent;
import org.example.infrastructure.persistence.entity.configurator.CarConfigurationJpaEntity;
import org.example.infrastructure.persistence.entity.order.CustomOrderJpaEntity;
import org.example.infrastructure.persistence.entity.order.StockOrderJpaEntity;
import org.example.infrastructure.repository.jpa.carmodel.CarModelDao;
import org.example.infrastructure.repository.jpa.configuration.CarConfigurationDao;
import org.example.infrastructure.repository.jpa.customorder.CustomOrderDao;
import org.example.infrastructure.repository.jpa.nodevariant.NodeVariantDao;
import org.example.infrastructure.repository.jpa.outbox.OutboxEventDao;
import org.example.infrastructure.repository.jpa.stockorder.StockOrderDao;
import org.example.infrastructure.repository.jpa.user.UserDao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutorService;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AssemblyResultIT extends BaseIT {
    @Autowired
    private AssemblyResultConsumer consumer;

    @Autowired
    private StockOrderDao orders;

    @Autowired
    private UserDao users;

    @Autowired
    private CustomOrderDao customOrders;

    @Autowired
    private CarModelDao models;

    @Autowired
    private CarConfigurationDao configurations;

    @Autowired
    private NodeVariantDao variants;

    @Test
    void customApprovalKeepsConfigurationAndAdvancesOnlyOnce() {
        var model = models.findAllByRemovedFalse().getFirst();
        var config = new CarConfigurationJpaEntity();
        config.setCarModel(model);
        variants.findByCompatibleModelIdsContainingAndRemovedFalse(model.getId())
                .forEach(option -> config.getSelectedNodes().putIfAbsent(option.getNodeType(), option));
        var order = new CustomOrderJpaEntity();
        order.setClient(users.findByRoleAndRemovedFalse(Role.USER).getFirst());
        order.setManager(users.findByRoleAndRemovedFalse(Role.MANAGER).getFirst());
        order.setCarModel(model);
        order.setConfiguration(configurations.saveAndFlush(config));
        order.setStatus(CustomOrderStatus.PAID);
        UUID id = customOrders.saveAndFlush(order).getId();
        var event = new OrderAssemblyResultEvent(id, "CUSTOM", true, "ok", "custom");

        consumer.handle(event);
        consumer.handle(event);

        var updated = customOrders.findById(id).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(CustomOrderStatus.AWAITING_DELIVERY);
        assertThat(updated.getConfiguration().getId()).isEqualTo(config.getId());
    }

    @Test
    void rejectedAssemblyNeverSilentlyCancelsPayment() {
        UUID id = stockOrder(StockOrderStatus.PAID);
        consumer.handle(new OrderAssemblyResultEvent(id, "STOCK", false, "missing car", "rejected"));
        assertThat(orders.findById(id).orElseThrow().getStatus()).isEqualTo(StockOrderStatus.PAID);
    }

    @Test
    void missingOrderPropagatesForRetry() {
        var event = new OrderAssemblyResultEvent(UUID.randomUUID(), "STOCK", true, "ok", "missing");
        assertThatThrownBy(() -> consumer.handle(event)).isInstanceOf(EntityNotFoundException.class);
    }

    @Autowired
    private StockOrderService orderService;

    @Autowired
    private OutboxEventDao outbox;

    private UUID stockOrder(StockOrderStatus status) {
        var order = new StockOrderJpaEntity();
        order.setClient(users.findByRoleAndRemovedFalse(Role.USER).getFirst());
        order.setManager(users.findByRoleAndRemovedFalse(Role.MANAGER).getFirst());
        order.setCarId(UUID.randomUUID());
        order.setStatus(status);
        return orders.saveAndFlush(order).getId();
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void simultaneousPaymentAndRetryCreateOneEvent() throws Exception {
        UUID id = stockOrder(StockOrderStatus.AWAITING_PAYMENT);
        var start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var executor = new DelegatingSecurityContextExecutorService(pool);
            Callable<Void> pay = () -> {
                start.await(5, TimeUnit.SECONDS);
                orderService.changeOrderStatus(id, StockOrderStatus.PAID);
                return null;
            };
            var first = executor.submit(pay);
            var second = executor.submit(pay);
            start.countDown();
            first.get(10, TimeUnit.SECONDS);
            second.get(10, TimeUnit.SECONDS);
        }
        orderService.changeOrderStatus(id, StockOrderStatus.PAID);
        assertThat(outbox.findAll()).filteredOn(row -> id.equals(row.getAggregateId())).hasSize(1);
    }

    @Test
    void approvalCannotReopenCompletedOrder() {
        UUID id = stockOrder(StockOrderStatus.PAID);
        var approval = new OrderAssemblyResultEvent(id, "STOCK", true, "ok", "retry");

        consumer.handle(approval);
        consumer.handle(approval);
        var ready = orders.findById(id).orElseThrow();
        assertThat(ready.getStatus()).isEqualTo(StockOrderStatus.CAR_READY);
        ready.setStatus(StockOrderStatus.COMPLETED);
        orders.saveAndFlush(ready);
        consumer.handle(approval);
        assertThat(orders.findById(id).orElseThrow().getStatus()).isEqualTo(StockOrderStatus.COMPLETED);
    }
}
