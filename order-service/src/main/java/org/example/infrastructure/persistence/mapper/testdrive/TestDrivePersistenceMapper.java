package org.example.infrastructure.persistence.mapper.testdrive;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.testdrive.TestDriveRequest;
import org.example.infrastructure.persistence.entity.testdrive.TestDriveRequestJpaEntity;
import org.example.infrastructure.persistence.entity.user.UserJpaEntity;
import org.example.infrastructure.persistence.mapper.user.UserPersistenceMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class TestDrivePersistenceMapper {

    private final UserPersistenceMapper userMapper;

    public TestDriveRequest toDomain(TestDriveRequestJpaEntity entity) {
        return new TestDriveRequest(
                entity.getId(),
                userMapper.toDomain(entity.getClient()),
                entity.getCarId(),
                entity.getDateTime()
        );
    }

    public TestDriveRequestJpaEntity toEntity(TestDriveRequest domain, UserJpaEntity client) {
        TestDriveRequestJpaEntity entity = new TestDriveRequestJpaEntity();
        entity.setId(domain.getId());
        entity.setClient(client);
        entity.setCarId(domain.getCarId());
        entity.setDateTime(domain.getDateTime());
        entity.setCreatedAt(Instant.now());
        return entity;
    }
}
