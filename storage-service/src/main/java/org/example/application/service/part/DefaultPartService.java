package org.example.application.service.part;

import lombok.RequiredArgsConstructor;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.model.part.Part;
import org.example.domain.model.valueobject.Money;
import org.example.domain.repository.PartRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefaultPartService implements PartService {
    private final PartRepository partRepository;

    @Override
    public Part createPart(String name, String description, Money price, int quantity, Set<UUID> compatibleCarModelIds) {
        Part part = new Part(UUID.randomUUID(), name, description, price, quantity, compatibleCarModelIds);
        partRepository.save(part);
        return part;
    }

    @Override
    public Part getPartById(UUID id) {
        return partRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Part not found: " + id));
    }

    @Override
    public List<Part> getAllParts() {
        return partRepository.findAll();
    }

    @Override
    public void updatePartName(UUID id, String newName) {
        Part part = getPartById(id);
        part.updateName(newName);
        partRepository.save(part);
    }

    @Override
    public void updatePartDescription(UUID id, String newDescription) {
        Part part = getPartById(id);
        part.updateDescription(newDescription);
        partRepository.save(part);
    }

    @Override
    public void updatePartPrice(UUID id, Money newPrice) {
        Part part = getPartById(id);
        part.updatePrice(newPrice);
        partRepository.save(part);
    }

    @Override
    public void updatePartQuantity(UUID id, int newQuantity) {
        Part part = getPartById(id);
        part.updateQuantity(newQuantity);
        partRepository.save(part);
    }

    @Override
    public void deletePart(UUID id) {
        getPartById(id);
        partRepository.deleteById(id);
    }
}
