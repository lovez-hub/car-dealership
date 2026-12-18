package org.example.application.service.part;

import org.example.domain.model.part.Part;
import org.example.domain.model.valueobject.Money;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface PartService {

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    Part createPart(String name, String description, Money price, int quantity, Set<UUID> compatibleCarModelIds);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    Part getPartById(UUID id);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    List<Part> getAllParts();

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    void updatePartName(UUID id, String newName);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    void updatePartDescription(UUID id, String newDescription);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    void updatePartPrice(UUID id, Money newPrice);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    void updatePartQuantity(UUID id, int newQuantity);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    void deletePart(UUID id);
}
