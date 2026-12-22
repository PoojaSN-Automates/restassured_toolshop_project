
package com.api.automation.services;

import com.api.automation.clients.RequestSpec;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CategoryService {

    // Get all categories
    public Response getAllCategories() {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                .when()
                    .get("/categories");
    }

    // Get all categories including subcategories
    public Response getCategoryTree() {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                .when()
                    .get("/categories/tree");
    }

    // Get a specific category including its subcategories
    public Response getCategoryById(String categoryId) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .pathParam("categoryId", categoryId)
                .when()
                    .get("/categories/tree/{categoryId}");
    }

    // Search categories by name
    public Response searchCategories(String searchText) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .queryParam("q", searchText)
                .when()
                    .get("/categories/search");
    }
}
