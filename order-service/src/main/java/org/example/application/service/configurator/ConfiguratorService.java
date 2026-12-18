package org.example.application.service.configurator;

import org.example.domain.model.configurator.CarConfiguration;
import org.example.domain.model.configurator.CarConfiguratorSession;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.configurator.NodeVariant;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ConfiguratorService {

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    CarConfiguratorSession startSession(UUID carModelId);

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    CarConfiguratorSession startSessionWithDefaults(UUID carModelId);

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    List<NodeVariant> getAvailableVariants(UUID carModelId);

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    List<NodeVariant> getAvailableVariantsByType(UUID carModelId, NodeType nodeType);

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    CarConfiguration buildConfiguration(UUID carModelId, Map<NodeType, UUID> variantSelections);
}
