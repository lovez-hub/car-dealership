package org.example.infrastructure.repository.jpa.car;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.car.Car;
import org.example.domain.model.valueobject.CarFilter;
import org.example.domain.repository.CarRepository;
import org.example.infrastructure.persistence.entity.car.CarJpaEntity;
import org.example.infrastructure.persistence.mapper.car.CarPersistenceMapper;
import org.example.infrastructure.repository.jpa.carmodel.CarModelDao;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaCarRepository implements CarRepository {

    private final CarDao carDao;
    private final CarModelDao carModelDao;
    private final CarPersistenceMapper mapper;

    @Override
    public void save(Car car) {
        carDao.save(mapper.toEntity(
                car,
                carModelDao.findByIdAndRemovedFalse(car.getModel().getId()).orElseThrow()
        ));
    }

    @Override
    public Optional<Car> findById(UUID id) {
        return carDao.findByIdAndRemovedFalse(id).map(mapper::toDomain);
    }

    @Override
    public List<Car> findAll() {
        return carDao.findAllByRemovedFalse().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Car> findAllAvailable() {
        return carDao.findAllByAvailableTrueAndRemovedFalse().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        carDao.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            carDao.save(entity);
        });
    }

    @Override
    public List<Car> findByFilter(CarFilter filter) {
        List<Specification<CarJpaEntity>> specs = new ArrayList<>();

        specs.add((root, query, cb) -> cb.isFalse(root.get("removed")));

        if (filter.getBrand() != null) {
            specs.add((root, query, cb) ->
                    cb.equal(cb.lower(root.get("model").get("brand")), filter.getBrand().toLowerCase()));
        }
        if (filter.getModel() != null) {
            specs.add((root, query, cb) ->
                    cb.equal(cb.lower(root.get("model").get("name")), filter.getModel().toLowerCase()));
        }
        if (filter.getColor() != null) {
            specs.add((root, query, cb) ->
                    cb.equal(root.get("color"), filter.getColor()));
        }
        if (filter.getBodyType() != null) {
            specs.add((root, query, cb) ->
                    cb.equal(root.get("bodyType"), filter.getBodyType()));
        }
        if (filter.getTransmissionType() != null) {
            specs.add((root, query, cb) ->
                    cb.equal(root.get("transmissionType"), filter.getTransmissionType()));
        }
        if (filter.getDriveType() != null) {
            specs.add((root, query, cb) ->
                    cb.equal(root.get("driveType"), filter.getDriveType()));
        }
        if (filter.getFuelType() != null) {
            specs.add((root, query, cb) ->
                    cb.equal(root.get("engineSpec").get("fuelType"), filter.getFuelType()));
        }
        if (filter.getMinPrice() != null) {
            specs.add((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("price").get("value"), filter.getMinPrice().value()));
        }
        if (filter.getMaxPrice() != null) {
            specs.add((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("price").get("value"), filter.getMaxPrice().value()));
        }
        if (filter.getMinPower() != null) {
            specs.add((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("engineSpec").get("power"), filter.getMinPower()));
        }
        if (filter.getMaxPower() != null) {
            specs.add((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("engineSpec").get("power"), filter.getMaxPower()));
        }
        if (filter.getMinVolume() != null) {
            specs.add((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("engineSpec").get("volume"), filter.getMinVolume()));
        }
        if (filter.getMaxVolume() != null) {
            specs.add((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("engineSpec").get("volume"), filter.getMaxVolume()));
        }

        return carDao.findAll(Specification.allOf(specs)).stream().map(mapper::toDomain).toList();
    }
}
