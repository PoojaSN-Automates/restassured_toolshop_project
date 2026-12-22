
package com.api.automation.services;

import com.api.automation.clients.RequestSpec;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class BrandService {

    // Get all brands
    public Response getAllBrands() {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                .when()
                    .get("/brands");
    }

    // Get brand by ID
    public Response getBrandById(String brandId) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .pathParam("brandId", brandId)
                .when()
                    .get("/brands/{brandId}");
    }

    // Search brands by name
    public Response searchBrands(String searchText) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .queryParam("q", searchText)
                .when()
                    .get("/brands/search");
    }
}
