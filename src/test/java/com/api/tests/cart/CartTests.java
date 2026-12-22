package com.api.tests.cart;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import com.api.automation.clients.RequestSpec;
import com.api.automation.models.CartCreateResponse;
import com.api.automation.models.CartItemRequest;
import com.api.automation.models.CartResponse;
import com.api.automation.services.CartService;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CartTests {

    private final CartService cartService = new CartService();

    private String cartId;

    // Create a fresh cart for the test
    private String createCartForTest() {

        Response response = cartService.createCart();

        Assert.assertEquals(
                response.statusCode(),
                201,
                "Cart creation failed: " + response.asString()
        );

        CartCreateResponse cartResponse =
                response.as(CartCreateResponse.class);

        Assert.assertNotNull(
                cartResponse.getId(),
                "Cart ID should not be null"
        );

        cartId = cartResponse.getId();

        return cartId;
    }

    // Get a valid product ID dynamically
    private String getProductId() {

        Response response =
                given()
                    .spec(RequestSpec.getRequestSpec())
                .when()
                    .get("/products");

        Assert.assertEquals(
                response.statusCode(),
                200,
                "Unable to retrieve products"
        );

        String productId =
                response.jsonPath().getString("data[0].id");

        Assert.assertNotNull(
                productId,
                "Product ID should not be null"
        );

        return productId;
    }

    // Cleanup after every test
    @AfterMethod
    public void cleanupCart() {

        if (cartId != null) {

            cartService.deleteCart(cartId);

            cartId = null;
        }
    }

    // 1. Create a new cart
    @Test
    public void verifyCartCreation() {

        String createdCartId = createCartForTest();

        Assert.assertFalse(
                createdCartId.isBlank(),
                "Cart ID should not be empty"
        );

        System.out.println(
                "Cart created successfully. Cart ID: "
                + createdCartId
        );
    }

    // 2. Add a product to the cart
    @Test
    public void verifyAddProductToCart() {

        createCartForTest();

        String productId = getProductId();

        CartItemRequest request =
                new CartItemRequest(productId, 2);

        Response response =
                cartService.addItemToCart(cartId, request);

        Assert.assertEquals(
                response.statusCode(),
                200,
                "Adding product failed: " + response.asString()
        );

        // Retrieve cart and verify the added product
        Response cartResponse =
                cartService.getCart(cartId);

        Assert.assertEquals(cartResponse.statusCode(), 200);

        CartResponse cart =
                cartResponse.as(CartResponse.class);

        Assert.assertNotNull(cart.getCartItems());

        Assert.assertEquals(cart.getCartItems().size(), 1);

        Assert.assertEquals(
                cart.getCartItems().get(0).getProductId(),
                productId
        );

        Assert.assertEquals(
                cart.getCartItems().get(0).getQuantity(),
                2
        );

        System.out.println("Product added successfully!");
    }

    // 3. Retrieve cart details
    @Test
    public void verifyGetCartDetails() {

        createCartForTest();

        String productId = getProductId();

        CartItemRequest request =
                new CartItemRequest(productId, 1);

        cartService.addItemToCart(cartId, request);

        Response response =
                cartService.getCart(cartId);

        Assert.assertEquals(
                response.statusCode(),
                200,
                "Get cart failed: " + response.asString()
        );

        CartResponse cart =
                response.as(CartResponse.class);

        Assert.assertEquals(cart.getId(), cartId);

        Assert.assertNotNull(cart.getCartItems());

        Assert.assertEquals(cart.getCartItems().size(), 1);

        System.out.println("Cart details retrieved successfully!");
    }

    // 4. Update product quantity
    @Test
    public void verifyUpdateProductQuantity() {

        createCartForTest();

        String productId = getProductId();

        // First add the product
        CartItemRequest addRequest =
                new CartItemRequest(productId, 1);

        cartService.addItemToCart(cartId, addRequest);

        // Now update its quantity to 3
        CartItemRequest updateRequest =
                new CartItemRequest(productId, 3);

        Response response =
                cartService.updateItemQuantity(
                        cartId,
                        updateRequest
                );

        Assert.assertEquals(
                response.statusCode(),
                200,
                "Quantity update failed: " + response.asString()
        );

        // Verify updated quantity
        Response cartResponse =
                cartService.getCart(cartId);

        CartResponse cart =
                cartResponse.as(CartResponse.class);

        Assert.assertEquals(
                cart.getCartItems().get(0).getQuantity(),
                3
        );

        System.out.println("Product quantity updated successfully!");
    }

    // 5. Remove a product from the cart
    @Test
    public void verifyRemoveProductFromCart() {

        createCartForTest();

        String productId = getProductId();

        CartItemRequest request =
                new CartItemRequest(productId, 1);

        cartService.addItemToCart(cartId, request);

        Response response =
                cartService.removeProduct(cartId, productId);

        Assert.assertEquals(
                response.statusCode(),
                204,
                "Product removal failed: " + response.asString()
        );

        // Verify cart is now empty
        Response cartResponse =
                cartService.getCart(cartId);

        CartResponse cart =
                cartResponse.as(CartResponse.class);

        Assert.assertTrue(
                cart.getCartItems().isEmpty(),
                "Cart should be empty after product removal"
        );

        System.out.println("Product removed successfully!");
    }

    // 6. Delete the entire cart
    @Test
    public void verifyDeleteCart() {

        createCartForTest();

        Response response =
                cartService.deleteCart(cartId);

        Assert.assertEquals(
                response.statusCode(),
                204,
                "Cart deletion failed: " + response.asString()
        );

        // Verify cart no longer exists
        Response getResponse =
                cartService.getCart(cartId);

        Assert.assertEquals(
                getResponse.statusCode(),
                404,
                "Deleted cart should return 404"
        );

        System.out.println("Cart deleted successfully!");

        // Already deleted; skip cleanup attempt
        cartId = null;
    }

    // 7. Negative test - retrieve non-existing cart
    @Test
    public void verifyGetInvalidCart() {

        Response response =
                cartService.getCart("invalid-cart-id-12345");

        Assert.assertEquals(
                response.statusCode(),
                404,
                "Expected 404 for invalid cart ID"
        );
    }

    // 8. Negative test - add product to non-existing cart
    @Test
    public void verifyAddProductToInvalidCart() {

        String productId = getProductId();

        CartItemRequest request =
                new CartItemRequest(productId, 1);

        Response response =
                cartService.addItemToCart(
                        "invalid-cart-id-12345",
                        request
                );

        Assert.assertEquals(
                response.statusCode(),
                404,
                "Expected 404 for invalid cart ID"
        );
    }

    // 9. Negative test - missing product ID
    @Test
    public void verifyAddProductWithoutProductId() {

        createCartForTest();

        CartItemRequest request =
                new CartItemRequest(null, 1);

        Response response =
                cartService.addItemToCart(cartId, request);

        Assert.assertEquals(
                response.statusCode(),
                422,
                "Expected 422 for missing product ID"
        );
    }

    // 10. Negative test - invalid quantity
    @Test
    public void verifyAddProductWithZeroQuantity() {

        createCartForTest();

        String productId = getProductId();

        CartItemRequest request =
                new CartItemRequest(productId, 0);

        Response response =
                cartService.addItemToCart(cartId, request);

        Assert.assertEquals(
                response.statusCode(),
                422,
                "Expected 422 for quantity zero"
        );
    }
}