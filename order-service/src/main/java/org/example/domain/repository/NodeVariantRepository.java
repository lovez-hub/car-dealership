package org.example.domain.repository;

import org.example.domain.model.configurator.NodeType;
import org.example.domain.model.configurator.NodeVariant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NodeVariantRepository {
    void save(NodeVariant variant);

    Optional<NodeVariant> findById(UUID id);

    List<NodeVariant> findAll();

    List<NodeVariant> findByNodeType(NodeType nodeType);

    List<NodeVariant> findCompatibleWithModel(UUID carModelId);

    void deleteById(UUID id);
}
