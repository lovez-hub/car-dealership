package org.example.domain.model.assembly;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exceptions.DomainValidationException;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class AssemblyOrder {

    @EqualsAndHashCode.Include
    private final UUID id;
    private final UUID sourceOrderId;
    private final AssemblyOrderType orderType;
    private final UUID carId;
    private final UUID carModelId;
    private final Set<UUID> requiredPartIds;
    private UUID assigneeId;
    private AssemblyOrderStatus status;
    private final Instant createdAt;

    public AssemblyOrder(UUID id, UUID sourceOrderId, AssemblyOrderType orderType,
                         UUID carId, UUID carModelId, Set<UUID> requiredPartIds) {
        if (sourceOrderId == null) throw new DomainValidationException("sourceOrderId cannot be null");
        if (orderType == null) throw new DomainValidationException("orderType cannot be null");
        this.id = id != null ? id : UUID.randomUUID();
        this.sourceOrderId = sourceOrderId;
        this.orderType = orderType;
        this.carId = carId;
        this.carModelId = carModelId;
        this.requiredPartIds = requiredPartIds != null ? new HashSet<>(requiredPartIds) : new HashSet<>();
        this.status = AssemblyOrderStatus.CREATED;
        this.createdAt = Instant.now();
    }

    public AssemblyOrder(UUID id, UUID sourceOrderId, AssemblyOrderType orderType,
                         UUID carId, UUID carModelId, Set<UUID> requiredPartIds,
                         UUID assigneeId, AssemblyOrderStatus status, Instant createdAt) {
        this.id = id;
        this.sourceOrderId = sourceOrderId;
        this.orderType = orderType;
        this.carId = carId;
        this.carModelId = carModelId;
        this.requiredPartIds = requiredPartIds != null ? new HashSet<>(requiredPartIds) : new HashSet<>();
        this.assigneeId = assigneeId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public void assignTo(UUID employeeId) {
        if (employeeId == null) throw new DomainValidationException("Assignee cannot be null");
        this.assigneeId = employeeId;
    }

    public void changeStatus(AssemblyOrderStatus newStatus) {
        if (!status.canTransitionTo(newStatus)) {
            throw new DomainValidationException(
                    "Cannot transition from " + status + " to " + newStatus);
        }
        this.status = newStatus;
    }
}
