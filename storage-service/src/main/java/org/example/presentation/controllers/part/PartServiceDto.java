package org.example.presentation.controllers.part;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

public class PartServiceDto {

    public record CreatePartRequest(
            @NotBlank String name,
            String description,
            @NotNull @Positive BigDecimal price,
            @PositiveOrZero int quantity,
            @NotNull @NotEmpty Set<UUID> compatibleCarModelIds
    ) {
    }

    public record UpdateNameRequest(
            @NotBlank String name
    ) {
    }

    public record UpdateDescriptionRequest(
            String description
    ) {
    }

    public record UpdatePriceRequest(
            @NotNull @Positive BigDecimal price
    ) {
    }

    public record UpdateQuantityRequest(
            @PositiveOrZero int quantity
    ) {
    }

    public record PartResponse(
            UUID id,
            String name,
            String description,
            BigDecimal price,
            int quantity,
            Set<UUID> compatibleCarModelIds
    ) {
    }
}
