package org.example.presentation.controllers.carmodel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.example.domain.model.configurator.NodeType;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

public class CarModelServiceDto {

    public record CreateCarModelRequest(
            @NotBlank String brand,
            @NotBlank String name,
            @NotNull @Positive BigDecimal price,
            Set<NodeType> requiredNodes
    ) {
    }

    public record CarModelResponse(
            UUID id,
            String brand,
            String name,
            BigDecimal price,
            Set<NodeType> requiredNodes
    ) {
    }
}
