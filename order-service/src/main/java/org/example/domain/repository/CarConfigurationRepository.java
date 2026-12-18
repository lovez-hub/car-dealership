package org.example.domain.repository;

import org.example.domain.model.configurator.CarConfiguration;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarConfigurationRepository {
    void save(CarConfiguration configuration);

    Optional<CarConfiguration> findById(UUID id);

    List<CarConfiguration> findAll();
}
