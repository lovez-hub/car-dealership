package org.example.presentation.controllers.configurator;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.application.service.configurator.ConfiguratorService;
import org.example.domain.model.configurator.NodeType;
import org.example.presentation.mapper.configurator.ConfiguratorApiMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/configurator")
@RequiredArgsConstructor
public class ConfiguratorController {

    private final ConfiguratorService configuratorService;
    private final ConfiguratorApiMapper mapper;

    @PostMapping("/{carModelId}/session")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ConfiguratorServiceDto.SessionResponse startSession(@PathVariable UUID carModelId) {
        return mapper.toResponse(configuratorService.startSession(carModelId));
    }

    @PostMapping("/{carModelId}/session/defaults")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ConfiguratorServiceDto.SessionResponse startSessionWithDefaults(@PathVariable UUID carModelId) {
        return mapper.toResponse(configuratorService.startSessionWithDefaults(carModelId));
    }

    @GetMapping("/{carModelId}/variants")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public List<ConfiguratorServiceDto.NodeVariantResponse> getVariants(@PathVariable UUID carModelId) {
        return configuratorService.getAvailableVariants(carModelId)
                .stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{carModelId}/variants/{nodeType}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public List<ConfiguratorServiceDto.NodeVariantResponse> getVariantsByType(
            @PathVariable UUID carModelId,
            @PathVariable NodeType nodeType
    ) {
        return configuratorService.getAvailableVariantsByType(carModelId, nodeType)
                .stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/build")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ConfiguratorServiceDto.ConfigurationResponse build(@Valid @RequestBody ConfiguratorServiceDto.BuildConfigurationRequest request) {
        return mapper.toResponse(configuratorService.buildConfiguration(request.carModelId(), request.variantSelections()));
    }
}
