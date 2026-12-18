package org.example.presentation.mapper.auth;

import org.example.application.service.auth.IdentityProvider;
import org.example.presentation.controllers.auth.AuthDto;
import org.springframework.stereotype.Component;

@Component
public class AuthApiMapper {

    public AuthDto.TokenResponse toResponse(IdentityProvider.TokenResponse tokenResponse) {
        return new AuthDto.TokenResponse(
                tokenResponse.accessToken(),
                tokenResponse.refreshToken(),
                tokenResponse.expiresIn(),
                tokenResponse.tokenType()
        );
    }
}
