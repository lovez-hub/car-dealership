package org.example.infrastructure.keycloak;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.RequiredArgsConstructor;
import org.example.application.service.auth.IdentityProvider;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.model.user.Role;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class KeycloakClient implements IdentityProvider {

    private final RestClient restClient;
    private final KeycloakProperties props;

    private static final Duration ROLE_CACHE_TTL = Duration.ofMinutes(5);

    private volatile String cachedAdminToken;
    private volatile Instant adminTokenExpiry = Instant.EPOCH;

    private record CachedRole(Map<String, Object> role, Instant expiry) {
    }

    private final Map<String, CachedRole> roleCache = new ConcurrentHashMap<>();

    @Override
    public IdentityProvider.TokenResponse login(String username, String password) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", props.getClientId());
        form.add("client_secret", props.getClientSecret());
        form.add("username", username);
        form.add("password", password);

        try {
            KeycloakTokenResponse response = restClient.post()
                    .uri(tokenUri())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(KeycloakTokenResponse.class);
            if (response == null) throw new IllegalStateException("Empty token response from Keycloak");
            return toTokenResponse(response);
        } catch (RestClientResponseException ex) {
            throw new DomainValidationException("Invalid credentials");
        }
    }

    @Override
    public IdentityProvider.TokenResponse refresh(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "refresh_token");
        form.add("client_id", props.getClientId());
        form.add("client_secret", props.getClientSecret());
        form.add("refresh_token", refreshToken);

        try {
            KeycloakTokenResponse response = restClient.post()
                    .uri(tokenUri())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(KeycloakTokenResponse.class);
            if (response == null) throw new IllegalStateException("Empty token response from Keycloak");
            return toTokenResponse(response);
        } catch (RestClientResponseException ex) {
            throw new DomainValidationException("Invalid or expired refresh token");
        }
    }

    @Override
    public void logout(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", props.getClientId());
        form.add("client_secret", props.getClientSecret());
        form.add("refresh_token", refreshToken);

        restClient.post()
                .uri(props.getUrl() + "/realms/" + props.getRealm() + "/protocol/openid-connect/logout")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public UUID createUser(String email, String password, Role role) {
        String adminToken = getAdminToken();

        Map<String, Object> body = Map.of(
                "username", email,
                "email", email,
                "enabled", true,
                "emailVerified", true,
                "requiredActions", List.of(),
                "credentials", List.of(Map.of(
                        "type", "password",
                        "value", password,
                        "temporary", false
                ))
        );

        try {
            var response = restClient.post()
                    .uri(adminUri("/users"))
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();

            String location = response.getHeaders().getFirst("Location");
            if (location == null) {
                throw new IllegalStateException("Keycloak did not return a Location header after user creation");
            }
            String userId = location.substring(location.lastIndexOf('/') + 1);

            try {
                assignRealmRole(adminToken, userId, role.name());
            } catch (Exception ex) {
                deleteUser(adminToken, userId);
                throw ex;
            }

            return UUID.fromString(userId);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 409) {
                throw new DomainValidationException("User with this email already exists");
            }
            throw ex;
        }
    }

    @Override
    public void deleteUser(UUID userId) {
        deleteUser(getAdminToken(), userId.toString());
    }

    @Override
    public void assignRole(UUID keycloakSub, Role role) {
        String adminToken = getAdminToken();
        String userId = keycloakSub.toString();

        List<Map<String, Object>> currentRoles = restClient.get()
                .uri(adminUri("/users/" + userId + "/role-mappings/realm"))
                .header("Authorization", "Bearer " + adminToken)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (currentRoles != null && !currentRoles.isEmpty()) {
            List<Map<String, Object>> appRoles = currentRoles.stream()
                    .filter(r -> {
                        String name = (String) r.get("name");
                        return name != null && !name.startsWith("default-roles") && !name.equals("offline_access") && !name.equals("uma_authorization");
                    })
                    .toList();
            if (!appRoles.isEmpty()) {
                restClient.method(org.springframework.http.HttpMethod.DELETE)
                        .uri(adminUri("/users/" + userId + "/role-mappings/realm"))
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(appRoles)
                        .retrieve()
                        .toBodilessEntity();
            }
        }

        assignRealmRole(adminToken, userId, role.name());
    }

    @Override
    public List<UserInfo> listUsers() {
        String adminToken = getAdminToken();
        List<Map<String, Object>> users = restClient.get()
                .uri(adminUri("/users?max=100"))
                .header("Authorization", "Bearer " + adminToken)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (users == null) return List.of();

        return users.stream().map(u -> {
            String id = (String) u.get("id");
            List<Map<String, Object>> roles = restClient.get()
                    .uri(adminUri("/users/" + id + "/role-mappings/realm"))
                    .header("Authorization", "Bearer " + adminToken)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            List<String> roleNames = roles == null ? List.of() : roles.stream()
                    .map(r -> (String) r.get("name"))
                    .filter(n -> n != null && !n.startsWith("default-roles") && !n.equals("offline_access") && !n.equals("uma_authorization"))
                    .toList();

            return new UserInfo(
                    UUID.fromString(id),
                    (String) u.get("username"),
                    (String) u.get("email"),
                    roleNames
            );
        }).toList();
    }

    private void deleteUser(String adminToken, String userId) {
        restClient.delete()
                .uri(adminUri("/users/" + userId))
                .header("Authorization", "Bearer " + adminToken)
                .retrieve()
                .toBodilessEntity();
    }

    private void assignRealmRole(String adminToken, String userId, String roleName) {
        CachedRole cached = roleCache.get(roleName);
        Map<String, Object> role;
        if (cached == null || Instant.now().isAfter(cached.expiry())) {
            role = restClient.get()
                    .uri(adminUri("/roles/" + roleName))
                    .header("Authorization", "Bearer " + adminToken)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (role == null) throw new IllegalStateException("Role '" + roleName + "' not found in Keycloak");
            roleCache.put(roleName, new CachedRole(role, Instant.now().plus(ROLE_CACHE_TTL)));
        } else {
            role = cached.role();
        }

        restClient.post()
                .uri(adminUri("/users/" + userId + "/role-mappings/realm"))
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(role))
                .retrieve()
                .toBodilessEntity();
    }

    private String getAdminToken() {
        if (Instant.now().isBefore(adminTokenExpiry)) {
            return cachedAdminToken;
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", "admin-cli");
        form.add("username", props.getAdmin().getUsername());
        form.add("password", props.getAdmin().getPassword());

        KeycloakTokenResponse response = restClient.post()
                .uri(props.getUrl() + "/realms/master/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(KeycloakTokenResponse.class);
        if (response == null) throw new IllegalStateException("Empty admin token response from Keycloak");

        cachedAdminToken = response.accessToken();
        adminTokenExpiry = Instant.now().plusSeconds(response.expiresIn() - 30);
        return cachedAdminToken;
    }

    @Override
    public String issuerUri() {
        return props.getUrl() + "/realms/" + props.getRealm();
    }

    private IdentityProvider.TokenResponse toTokenResponse(KeycloakTokenResponse r) {
        return new IdentityProvider.TokenResponse(r.accessToken(), r.refreshToken(), r.expiresIn(), r.tokenType());
    }

    private String tokenUri() {
        return props.getUrl() + "/realms/" + props.getRealm() + "/protocol/openid-connect/token";
    }

    private String adminUri(String path) {
        return props.getUrl() + "/admin/realms/" + props.getRealm() + path;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record KeycloakTokenResponse(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("refresh_token") String refreshToken,
            @JsonProperty("expires_in") long expiresIn,
            @JsonProperty("refresh_expires_in") long refreshExpiresIn,
            @JsonProperty("token_type") String tokenType
    ) {
    }
}
