package org.example.domain.model.order;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.model.user.User;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class StockOrder {
    @EqualsAndHashCode.Include
    private final UUID id;
    private final User client;
    private final User manager;
    private final UUID carId;
    private final OffsetDateTime createdAt;
    private StockOrderStatus status;

    public StockOrder(UUID id, User client, User manager, UUID carId) {
        this(id, client, manager, carId, OffsetDateTime.now(ZoneOffset.UTC));
    }

    public StockOrder(UUID id, User client, User manager, UUID carId, OffsetDateTime createdAt) {
        if (client == null) throw new DomainValidationException("Client cannot be null");
        if (manager == null) throw new DomainValidationException("Manager cannot be null");
        if (carId == null) throw new DomainValidationException("Car cannot be null");
        if (createdAt == null) throw new DomainValidationException("Created at cannot be null");
        this.id = id;
        this.client = client;
        this.manager = manager;
        this.carId = carId;
        this.createdAt = createdAt;
        this.status = StockOrderStatus.PLACED;
    }

    public StockOrder(UUID id, User client, User manager, UUID carId, OffsetDateTime createdAt, StockOrderStatus status) {
        this(id, client, manager, carId, createdAt);
        this.status = status;
    }

    public void changeStatus(StockOrderStatus newStatus) {
        if (!status.canTransitionTo(newStatus)) {
            throw new DomainValidationException(
                    "Cannot transition from " + status + " to " + newStatus
            );
        }
        this.status = newStatus;
    }
}
