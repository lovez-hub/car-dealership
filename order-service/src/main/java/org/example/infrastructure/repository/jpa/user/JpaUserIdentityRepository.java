package org.example.infrastructure.repository.jpa.user;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.user.User;
import org.example.domain.repository.UserIdentityRepository;
import org.example.infrastructure.persistence.entity.user.UserIdentityJpaEntity;
import org.example.infrastructure.persistence.mapper.user.UserPersistenceMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaUserIdentityRepository implements UserIdentityRepository {

    private final UserIdentityDao userIdentityDao;
    private final UserDao userDao;
    private final UserPersistenceMapper userMapper;

    @Override
    public void save(UUID userId, String issuer, UUID sub) {
        UserIdentityJpaEntity entity = new UserIdentityJpaEntity(
                UUID.randomUUID(),
                userDao.findById(userId).orElseThrow(),
                issuer,
                sub
        );
        userIdentityDao.save(entity);
    }

    @Override
    public Optional<User> findUserByIssuerAndSub(String issuer, UUID sub) {
        return userIdentityDao.findByIssuerAndSub(issuer, sub)
                .map(entity -> userMapper.toDomain(entity.getUser()));
    }
}
