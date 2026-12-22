
package com.api.automation.services;

import com.api.automation.clients.RequestSpec;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ProductService {

    // Get all products
    public Response getAllProducts() {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                .when()
                    .get("/products");
    }

    // Get product by ID
    public Response getProductById(String productId) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .pathParam("productId", productId)
                .when()
                    .get("/products/{productId}");
    }

    // Search products by name
    public Response searchProducts(String searchText) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .queryParam("q", searchText)
                .when()
                    .get("/products/search");
    }

    // Filter products by price range
    public Response filterProductsByPrice(
            int minimumPrice, int maximumPrice) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .queryParam(
                        "between",
                        "price," + minimumPrice + "," + maximumPrice)
                .when()
                    .get("/products");
    }

    // Sort products by price
    public Response sortProductsByPrice() {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .queryParam("sort", "price,asc")
                .when()
                    .get("/products");
    }

    // Get products by page number
    public Response getProductsByPage(int pageNumber) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .queryParam("page", pageNumber)
                .when()
                    .get("/products");
    }

    // Search products by name and page
    public Response searchProductsByPage(
            String searchText, int pageNumber) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .queryParam("q", searchText)
                    .queryParam("page", pageNumber)
                .when()
                    .get("/products/search");
    }
}
