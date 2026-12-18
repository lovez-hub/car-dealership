package org.example.infrastructure.repository.jpa.carmodel;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.car.CarModel;
import org.example.domain.model.configurator.NodeType;
import org.example.domain.repository.CarModelRepository;
import org.example.infrastructure.persistence.entity.car.CarModelJpaEntity;
import org.example.infrastructure.persistence.mapper.car.CarModelPersistenceMapper;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaCarModelRepository implements CarModelRepository {

    private final CarModelDao carModelDao;
    private final CarModelPersistenceMapper mapper;

    @Override
    public void save(CarModel carModel) {
        carModelDao.save(mapper.toEntity(carModel));
    }

    @Override
    public Optional<CarModel> findById(UUID id) {
        return carModelDao.findByIdAndRemovedFalse(id).map(mapper::toDomain);
    }

    @Override
    public List<CarModel> findAll() {
        return carModelDao.findAllByRemovedFalse().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<CarModel> findByFilter(String brand, Set<NodeType> requiredNodes) {
        List<Specification<CarModelJpaEntity>> specs = new ArrayList<>();

        specs.add((root, query, cb) -> cb.isFalse(root.get("removed")));

        if (brand != null && !brand.isBlank()) {
            specs.add((root, query, cb) ->
                    cb.equal(cb.lower(root.get("brand")), brand.toLowerCase()));
        }

        if (requiredNodes != null && !requiredNodes.isEmpty()) {
            for (NodeType nodeType : requiredNodes) {
                specs.add((root, query, cb) -> {
                    query.distinct(true);
                    return cb.isMember(nodeType, root.get("requiredNodes"));
                });
            }
        }

        return carModelDao.findAll(Specification.allOf(specs)).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        carModelDao.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            carModelDao.save(entity);
        });
    }
}
