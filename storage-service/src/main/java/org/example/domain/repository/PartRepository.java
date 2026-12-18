package org.example.domain.repository;

import org.example.domain.model.part.Part;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PartRepository {
    void save(Part part);

    Optional<Part> findById(UUID id);

    List<Part> findAll();

    void deleteById(UUID id);
}
