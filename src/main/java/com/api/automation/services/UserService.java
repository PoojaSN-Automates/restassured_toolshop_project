
package com.api.automation.services;

import com.api.automation.clients.RequestSpec;
import com.api.automation.models.RegisterRequest;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserService {

    // Register a new user
    public Response registerUser(RegisterRequest request) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .body(request)
                .when()
                    .post("/users/register");
    }
}
