package org.example.presentation.controllers.configurator;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.example.domain.model.configurator.NodeType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ConfiguratorServiceDto {

    public record BuildConfigurationRequest(
            @NotNull UUID carModelId,
            @NotNull @NotEmpty Map<NodeType, UUID> variantSelections
    ) {
    }

    public record NodeVariantResponse(
            UUID id,
            String name,
            NodeType nodeType,
            BigDecimal surcharge,
            boolean isDefault,
            Set<UUID> compatibleModelIds
    ) {
    }

    public record ConfigurationResponse(
            UUID id,
            UUID carModelId,
            String carModelBrand,
            String carModelName,
            Map<NodeType, NodeVariantResponse> nodes,
            BigDecimal totalPrice
    ) {
    }

    public record SessionResponse(
            UUID carModelId,
            String carModelBrand,
            String carModelName,
            Map<NodeType, NodeVariantResponse> selectedNodes,
            List<NodeType> missingNodes,
            boolean complete,
            BigDecimal currentPrice
    ) {
    }
}
