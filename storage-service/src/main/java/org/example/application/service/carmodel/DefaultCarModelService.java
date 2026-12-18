package org.example.application.service.carmodel;

import lombok.RequiredArgsConstructor;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.model.car.CarModel;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.valueobject.Money;
import org.example.domain.repository.CarModelRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefaultCarModelService implements CarModelService {

    private final CarModelRepository carModelRepository;

    @Override
    public CarModel createCarModel(String brand, String name, BigDecimal price, Set<NodeType> requiredNodes) {
        Set<NodeType> nodes = (requiredNodes != null && !requiredNodes.isEmpty())
                ? requiredNodes
                : Set.of();
        CarModel carModel = new CarModel(UUID.randomUUID(), brand, name, new Money(price), nodes);
        carModelRepository.save(carModel);
        return carModel;
    }

    @Override
    public CarModel getCarModelById(UUID id) {
        return carModelRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Car model not found: " + id));
    }

    @Override
    public List<CarModel> getAllCarModels() {
        return carModelRepository.findAll();
    }

    @Override
    public List<CarModel> getCarModelsByFilter(String brand, Set<NodeType> nodeTypes) {
        return carModelRepository.findByFilter(brand, nodeTypes);
    }

    @Override
    public void deleteCarModel(UUID id) {
        getCarModelById(id);
        carModelRepository.deleteById(id);
    }
}
