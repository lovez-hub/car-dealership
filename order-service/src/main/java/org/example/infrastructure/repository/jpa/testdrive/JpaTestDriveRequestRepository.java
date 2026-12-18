package org.example.infrastructure.repository.jpa.testdrive;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.testdrive.TestDriveRequest;
import org.example.domain.repository.TestDriveRequestRepository;
import org.example.infrastructure.persistence.mapper.testdrive.TestDrivePersistenceMapper;
import org.example.infrastructure.repository.jpa.user.UserDao;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaTestDriveRequestRepository implements TestDriveRequestRepository {

    private final TestDriveRequestDao testDriveRequestDao;
    private final UserDao userDao;
    private final TestDrivePersistenceMapper mapper;

    @Override
    public void save(TestDriveRequest request) {
        testDriveRequestDao.save(mapper.toEntity(
                request,
                userDao.findByIdAndRemovedFalse(request.getClient().getId()).orElseThrow()
        ));
    }

    @Override
    public Optional<TestDriveRequest> findById(UUID id) {
        return testDriveRequestDao.findByIdAndRemovedFalse(id).map(mapper::toDomain);
    }

    @Override
    public List<TestDriveRequest> findAll() {
        return testDriveRequestDao.findAllByRemovedFalse().stream().map(mapper::toDomain).toList();
    }
}
