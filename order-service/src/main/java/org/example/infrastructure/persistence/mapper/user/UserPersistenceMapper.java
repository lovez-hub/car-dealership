package org.example.infrastructure.persistence.mapper.user;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.user.User;
import org.example.domain.model.valueobject.Email;
import org.example.infrastructure.persistence.entity.user.UserJpaEntity;
import org.example.infrastructure.persistence.mapper.EmbeddableMapper;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserPersistenceMapper {

    private final ModelMapper modelMapper;
    private final EmbeddableMapper embeddableMapper;

    public User toDomain(UserJpaEntity entity) {
        return new User(entity.getId(), entity.getName(), new Email(entity.getEmail().getValue()), entity.getRole());
    }

    public UserJpaEntity toEntity(User domain) {
        UserJpaEntity entity = modelMapper.map(domain, UserJpaEntity.class);
        entity.setEmail(embeddableMapper.toEmbeddable(domain.getEmail()));
        return entity;
    }
}
