package org.example.application.service.carmodel;

import org.example.domain.model.car.CarModel;
import org.example.domain.model.configurator.NodeType;
import org.springframework.security.access.prepost.PreAuthorize;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface CarModelService {

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    CarModel createCarModel(String brand, String name, BigDecimal price, Set<NodeType> requiredNodes);

    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    CarModel getCarModelById(UUID id);

    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    List<CarModel> getAllCarModels();

    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    List<CarModel> getCarModelsByFilter(String brand, Set<NodeType> nodeTypes);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    void deleteCarModel(UUID id);
}
