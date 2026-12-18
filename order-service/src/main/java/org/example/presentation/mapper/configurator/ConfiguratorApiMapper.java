package org.example.presentation.mapper.configurator;

import org.example.domain.model.configurator.CarConfiguration;
import org.example.domain.model.configurator.CarConfiguratorSession;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.configurator.NodeVariant;
import org.example.presentation.controllers.configurator.ConfiguratorServiceDto;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ConfiguratorApiMapper {

    private final ModelMapper modelMapper;

    public ConfiguratorApiMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;

        Converter<NodeVariant, ConfiguratorServiceDto.NodeVariantResponse> nodeVariantConverter = ctx -> {
            NodeVariant s = ctx.getSource();
            return new ConfiguratorServiceDto.NodeVariantResponse(
                    s.getId(), s.getName(), s.getNodeType(),
                    s.getSurcharge().value(), s.isDefault(), s.getCompatibleModelIds()
            );
        };

        Converter<CarConfiguration, ConfiguratorServiceDto.ConfigurationResponse> configConverter = ctx -> {
            CarConfiguration s = ctx.getSource();
            var nodes = s.getSelectedNodes().entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, e -> toResponse(e.getValue())));
            return new ConfiguratorServiceDto.ConfigurationResponse(
                    s.getId(), s.getCarModel().getId(), s.getCarModel().getBrand(), s.getCarModel().getName(),
                    nodes, s.getTotalPrice().value()
            );
        };

        modelMapper.addConverter(nodeVariantConverter, NodeVariant.class, ConfiguratorServiceDto.NodeVariantResponse.class);
        modelMapper.addConverter(configConverter, CarConfiguration.class, ConfiguratorServiceDto.ConfigurationResponse.class);
    }

    public ConfiguratorServiceDto.NodeVariantResponse toResponse(NodeVariant variant) {
        return modelMapper.map(variant, ConfiguratorServiceDto.NodeVariantResponse.class);
    }

    public ConfiguratorServiceDto.ConfigurationResponse toResponse(CarConfiguration config) {
        return modelMapper.map(config, ConfiguratorServiceDto.ConfigurationResponse.class);
    }

    public ConfiguratorServiceDto.SessionResponse toResponse(CarConfiguratorSession session) {
        Map<NodeType, ConfiguratorServiceDto.NodeVariantResponse> nodes =
                session.getSelectedNodes().entrySet().stream()
                        .collect(Collectors.toMap(Map.Entry::getKey, e -> toResponse(e.getValue())));
        return new ConfiguratorServiceDto.SessionResponse(
                session.getCarModel().getId(),
                session.getCarModel().getBrand(),
                session.getCarModel().getName(),
                nodes,
                session.getMissingNodes(),
                session.isComplete(),
                session.getCurrentPrice().value()
        );
    }
}
