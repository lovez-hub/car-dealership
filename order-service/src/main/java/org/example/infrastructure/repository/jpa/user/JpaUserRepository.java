package org.example.infrastructure.repository.jpa.user;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.user.Role;
import org.example.domain.model.user.User;
import org.example.domain.repository.UserRepository;
import org.example.infrastructure.persistence.mapper.user.UserPersistenceMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaUserRepository implements UserRepository {

    private final UserDao userDao;
    private final UserPersistenceMapper mapper;

    @Override
    public void save(User user) {
        userDao.save(mapper.toEntity(user));
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userDao.findByIdAndRemovedFalse(id).map(mapper::toDomain);
    }

    @Override
    public List<User> findAll() {
        return userDao.findAllByRemovedFalse().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<User> findByRole(Role role) {
        return userDao.findByRoleAndRemovedFalse(role).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        userDao.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            userDao.save(entity);
        });
    }
}
