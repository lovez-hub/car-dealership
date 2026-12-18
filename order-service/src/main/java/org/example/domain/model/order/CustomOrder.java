package org.example.domain.model.order;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.model.car.CarModel;
import org.example.domain.model.configurator.CarConfiguration;
import org.example.domain.model.user.User;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class CustomOrder {
    @EqualsAndHashCode.Include
    private final UUID id;
    private final User client;
    private final User manager;
    private final CarModel carModel;
    private final CarConfiguration configuration;
    private final OffsetDateTime createdAt;
    private CustomOrderStatus status;

    public CustomOrder(UUID id, User client, User manager, CarModel carModel, CarConfiguration configuration) {
        this(id, client, manager, carModel, configuration, OffsetDateTime.now(ZoneOffset.UTC));
    }

    public CustomOrder(UUID id, User client, User manager, CarModel carModel, CarConfiguration configuration, OffsetDateTime createdAt) {
        if (client == null) throw new DomainValidationException("Client cannot be null");
        if (manager == null) throw new DomainValidationException("Manager cannot be null");
        if (carModel == null) throw new DomainValidationException("Car model cannot be null");
        if (configuration == null) throw new DomainValidationException("Configuration cannot be null");
        if (createdAt == null) throw new DomainValidationException("Created at cannot be null");
        this.id = id;
        this.client = client;
        this.manager = manager;
        this.carModel = carModel;
        this.configuration = configuration;
        this.createdAt = createdAt;
        this.status = CustomOrderStatus.PLACED;
    }

    public CustomOrder(UUID id, User client, User manager, CarModel carModel, CarConfiguration configuration, OffsetDateTime createdAt, CustomOrderStatus status) {
        this(id, client, manager, carModel, configuration, createdAt);
        this.status = status;
    }

    public void changeStatus(CustomOrderStatus newStatus) {
        if (!status.canTransitionTo(newStatus)) {
            throw new DomainValidationException(
                    "Cannot transition from " + status + " to " + newStatus
            );
        }
        this.status = newStatus;
    }
}
