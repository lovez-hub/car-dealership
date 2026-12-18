package org.example.application.service.configurator;

import lombok.RequiredArgsConstructor;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.model.car.CarModel;
import org.example.domain.model.configurator.CarConfiguration;
import org.example.domain.model.configurator.CarConfiguratorSession;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.configurator.NodeVariant;
import org.example.domain.repository.CarConfigurationRepository;
import org.example.domain.repository.CarModelRepository;
import org.example.domain.repository.NodeVariantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DefaultConfiguratorService implements ConfiguratorService {
    private final CarModelRepository carModelRepository;
    private final NodeVariantRepository nodeVariantRepository;
    private final CarConfigurationRepository carConfigurationRepository;

    @Override
    public CarConfiguratorSession startSession(UUID carModelId) {
        CarModel carModel = carModelRepository.findById(carModelId)
                .orElseThrow(() -> new EntityNotFoundException("Car model not found: " + carModelId));
        return new CarConfiguratorSession(carModel);
    }

    @Override
    public CarConfiguratorSession startSessionWithDefaults(UUID carModelId) {
        CarModel carModel = carModelRepository.findById(carModelId)
                .orElseThrow(() -> new EntityNotFoundException("Car model not found: " + carModelId));

        List<NodeVariant> defaults = nodeVariantRepository.findCompatibleWithModel(carModelId).stream()
                .filter(NodeVariant::isDefault)
                .toList();

        CarConfiguratorSession session = new CarConfiguratorSession(carModel);
        defaults.forEach(session::selectNode);
        return session;
    }

    @Override
    public List<NodeVariant> getAvailableVariants(UUID carModelId) {
        carModelRepository.findById(carModelId)
                .orElseThrow(() -> new EntityNotFoundException("Car model not found: " + carModelId));
        return nodeVariantRepository.findCompatibleWithModel(carModelId);
    }

    @Override
    public List<NodeVariant> getAvailableVariantsByType(UUID carModelId, NodeType nodeType) {
        carModelRepository.findById(carModelId)
                .orElseThrow(() -> new EntityNotFoundException("Car model not found: " + carModelId));
        return nodeVariantRepository.findCompatibleWithModel(carModelId).stream()
                .filter(v -> v.getNodeType() == nodeType)
                .toList();
    }

    @Override
    public CarConfiguration buildConfiguration(UUID carModelId, Map<NodeType, UUID> variantSelections) {
        CarModel carModel = carModelRepository.findById(carModelId)
                .orElseThrow(() -> new EntityNotFoundException("Car model not found: " + carModelId));

        Map<NodeType, NodeVariant> selectedNodes = variantSelections.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> nodeVariantRepository.findById(entry.getValue())
                                .orElseThrow(() -> new EntityNotFoundException(
                                        "Node variant not found: " + entry.getValue()))
                ));

        CarConfiguration configuration = new CarConfiguration(UUID.randomUUID(), carModel, selectedNodes);
        carConfigurationRepository.save(configuration);
        return configuration;
    }
}
