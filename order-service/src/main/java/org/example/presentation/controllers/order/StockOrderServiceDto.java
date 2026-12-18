package org.example.presentation.controllers.order;

import jakarta.validation.constraints.NotNull;
import org.example.domain.model.order.StockOrderStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public class StockOrderServiceDto {

    public record CreateStockOrderRequest(
            @NotNull UUID carId
    ) {
    }

    public record ChangeStatusRequest(
            @NotNull StockOrderStatus status
    ) {
    }

    public record StockOrderResponse(
            UUID id,
            UUID clientId,
            String clientName,
            UUID managerId,
            String managerName,
            UUID carId,
            OffsetDateTime createdAt,
            StockOrderStatus status
    ) {
    }
}
