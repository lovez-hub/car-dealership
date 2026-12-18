package org.example.presentation.controllers.order;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.order.CustomOrderStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public class CustomOrderServiceDto {

    public record CreateCustomOrderRequest(
            @NotNull UUID carModelId,
            @NotNull @NotEmpty Map<NodeType, UUID> variantSelections
    ) {
    }

    public record ChangeStatusRequest(
            @NotNull CustomOrderStatus status
    ) {
    }

    public record CustomOrderResponse(
            UUID id,
            UUID clientId,
            String clientName,
            UUID managerId,
            String managerName,
            UUID carModelId,
            String carModelBrand,
            String carModelName,
            UUID configurationId,
            BigDecimal totalPrice,
            OffsetDateTime createdAt,
            CustomOrderStatus status
    ) {
    }
}
