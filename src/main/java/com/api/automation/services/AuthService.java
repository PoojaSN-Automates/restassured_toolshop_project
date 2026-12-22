
package com.api.automation.services;

import com.api.automation.clients.RequestSpec;
import com.api.automation.models.LoginRequest;
import com.api.automation.models.LoginResponse;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AuthService {

    private static volatile String accessToken;

    // Return existing token or log in once
    public static synchronized String getAccessToken() {

        if (accessToken == null || accessToken.isBlank()) {
            accessToken = loginAndGetToken();
        }

        return accessToken;
    }

    // Login using environment credentials
    private static String loginAndGetToken() {

        String email = System.getenv("TOOLSHOP_EMAIL");
        String password = System.getenv("TOOLSHOP_PASSWORD");

        if (email == null || password == null
                || email.isBlank() || password.isBlank()) {

            throw new IllegalStateException(
                    "Please configure TOOLSHOP_EMAIL and "
                    + "TOOLSHOP_PASSWORD environment variables.");
        }

        LoginRequest request =
                new LoginRequest(email, password);

        Response response = login(request);

        if (response.statusCode() != 200) {

            throw new RuntimeException(
                    "Login failed. HTTP Status: "
                    + response.statusCode());
        }

        LoginResponse loginResponse =
                response.as(LoginResponse.class);

        if (loginResponse.getAccessToken() == null
                || loginResponse.getAccessToken().isBlank()) {

            throw new RuntimeException(
                    "Access token is missing.");
        }

        return loginResponse.getAccessToken();
    }

    // Login using supplied credentials
    public static Response login(LoginRequest request) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .body(request)
                .when()
                    .post("/users/login");
    }

    // Clear cached token
    public static synchronized void clearToken() {
        accessToken = null;
    }
}
