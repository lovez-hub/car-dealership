package org.example.infrastructure.repository.jpa.part;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.part.Part;
import org.example.domain.repository.PartRepository;
import org.example.infrastructure.persistence.mapper.part.PartPersistenceMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaPartRepository implements PartRepository {

    private final PartDao partDao;
    private final PartPersistenceMapper mapper;

    @Override
    public void save(Part part) {
        partDao.save(mapper.toEntity(part));
    }

    @Override
    public Optional<Part> findById(UUID id) {
        return partDao.findByIdAndRemovedFalse(id).map(mapper::toDomain);
    }

    @Override
    public List<Part> findAll() {
        return partDao.findAllByRemovedFalse().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        partDao.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            partDao.save(entity);
        });
    }
}
