package org.example.presentation.mapper.user;

import org.example.domain.model.user.User;
import org.example.presentation.controllers.user.UserServiceDto;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class UserApiMapper {

    private final ModelMapper modelMapper;

    public UserApiMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;

        Converter<User, UserServiceDto.UserResponse> userConverter = ctx -> {
            User s = ctx.getSource();
            return new UserServiceDto.UserResponse(s.getId(), s.getName(), s.getEmail().value(), s.getRole());
        };

        modelMapper.addConverter(userConverter, User.class, UserServiceDto.UserResponse.class);
    }

    public UserServiceDto.UserResponse toResponse(User user) {
        return modelMapper.map(user, UserServiceDto.UserResponse.class);
    }
}
