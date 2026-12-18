package org.example.presentation.controllers.assembly;

import jakarta.validation.constraints.NotNull;
import org.example.domain.model.assembly.AssemblyOrderStatus;
import org.example.domain.model.assembly.AssemblyOrderType;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public class AssemblyOrderServiceDto {

    public record CreateRequest(
            @NotNull UUID sourceOrderId,
            @NotNull AssemblyOrderType orderType,
            UUID carId,
            UUID carModelId,
            Set<UUID> requiredPartIds
    ) {}

    public record UpdateStatusRequest(
            @NotNull AssemblyOrderStatus status
    ) {}

    public record AssignRequest(
            @NotNull UUID assigneeId
    ) {}

    public record AssemblyOrderResponse(
            UUID id,
            UUID sourceOrderId,
            AssemblyOrderType orderType,
            UUID carId,
            UUID carModelId,
            Set<UUID> requiredPartIds,
            UUID assigneeId,
            AssemblyOrderStatus status,
            Instant createdAt
    ) {}
}
