package com.example.demo.service;

import com.example.demo.dto.LoginResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.Map;

@Service
public class AuthService {

    private final String keycloakUrl = "http://localhost:9090/realms/Oauth/protocol/openid-connect";
    private final String clientId = "auth-service";
    private final String clientSecret = "<CLIENT_SECRET>";
    private final RestTemplate restTemplate = new RestTemplate();

    public LoginResponseDto login(String username, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String body = "grant_type=password&client_id=" + clientId +
                "&client_secret=" + clientSecret +
                "&username=" + username +
                "&password=" + password;

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                keycloakUrl + "/token", entity, Map.class);

        return new LoginResponseDto(
                (String) response.getBody().get("access_token"),
                (String) response.getBody().get("refresh_token")
        );
    }

    public LoginResponseDto refreshToken(String refreshToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String body = "grant_type=refresh_token&client_id=" + clientId +
                "&client_secret=" + clientSecret +
                "&refresh_token=" + refreshToken;

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                keycloakUrl + "/token", entity, Map.class);

        return new LoginResponseDto(
                (String) response.getBody().get("access_token"),
                (String) response.getBody().get("refresh_token")
        );
    }

    public void validateToken(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String body = "token=" + token +
                "&client_id=" + clientId +
                "&client_secret=" + clientSecret;

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "http://localhost:9090/realms/Oauth/protocol/openid-connect/token/introspect",
                entity,
                Map.class
        );

        Boolean active = (Boolean) response.getBody().get("active");
        if (active == null || !active) {
            throw new RuntimeException("Invalid or expired token");
        }
    }


    public void registerUser(String username, String password, String role) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String adminBody = "grant_type=password&client_id=admin-cli" +
                "&username=admin&password=admin";

        ResponseEntity<Map> adminTokenResponse = restTemplate.postForEntity(
                "http://localhost:9090/realms/master/protocol/openid-connect/token",
                new HttpEntity<>(adminBody, headers),
                Map.class
        );

        String adminAccessToken = (String) adminTokenResponse.getBody().get("access_token");

        HttpHeaders userHeaders = new HttpHeaders();
        userHeaders.setContentType(MediaType.APPLICATION_JSON);
        userHeaders.setBearerAuth(adminAccessToken);

        Map<String, Object> userJson = Map.of(
                "username", username,
                "enabled", true,
                "credentials", new Map[]{ Map.of("type", "password", "value", password, "temporary", false) }
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(userJson, userHeaders);

        restTemplate.postForEntity(
                "http://localhost:9090/admin/realms/Oauth/users",
                request,
                String.class
        );

        ResponseEntity<Map[]> rolesResp = restTemplate.exchange(
                "http://localhost:9090/admin/realms/Oauth/roles",
                HttpMethod.GET,
                new HttpEntity<>(userHeaders),
                Map[].class
        );

        String roleId = null;
        for (Map r : rolesResp.getBody()) {
            if (r.get("name").equals(role)) {
                roleId = (String) r.get("id");
                break;
            }
        }

        ResponseEntity<Map[]> usersResp = restTemplate.exchange(
                "http://localhost:9090/admin/realms/Oauth/users?username=" + username,
                HttpMethod.GET,
                new HttpEntity<>(userHeaders),
                Map[].class
        );

        String userId = (String) usersResp.getBody()[0].get("id");

        restTemplate.postForEntity(
                "http://localhost:9090/admin/realms/Oauth/users/" + userId + "/role-mappings/realm",
                new HttpEntity<>(new Map[]{ Map.of("id", roleId, "name", role) }, userHeaders),
                String.class
        );
    }

}
