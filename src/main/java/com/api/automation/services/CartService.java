package com.api.automation.services;

import com.api.automation.clients.RequestSpec;
import com.api.automation.models.CartItemRequest;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CartService {

    // Create a new cart
    public Response createCart() {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                .when()
                    .post("/carts");
    }

    // Add a product to the cart
    public Response addItemToCart(
            String cartId,
            CartItemRequest request) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .body(request)
                .when()
                    .post("/carts/" + cartId);
    }

    // Retrieve cart details
    public Response getCart(String cartId) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                .when()
                    .get("/carts/" + cartId);
    }

    // Update product quantity
    public Response updateItemQuantity(
            String cartId,
            CartItemRequest request) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .body(request)
                .when()
                    .put("/carts/" + cartId + "/product/quantity");
    }

    // Remove a product from the cart
    public Response removeProduct(
            String cartId,
            String productId) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                .when()
                    .delete("/carts/" + cartId
                            + "/product/" + productId);
    }

    // Delete the entire cart
    public Response deleteCart(String cartId) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                .when()
                    .delete("/carts/" + cartId);
    }
}