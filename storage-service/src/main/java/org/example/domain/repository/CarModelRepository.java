package org.example.domain.repository;

import org.example.domain.model.car.CarModel;
import org.example.domain.model.configurator.NodeType;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface CarModelRepository {
    void save(CarModel carModel);

    Optional<CarModel> findById(UUID id);

    List<CarModel> findAll();

    List<CarModel> findByFilter(String brand, Set<NodeType> requiredNodes);

    void deleteById(UUID id);
}
