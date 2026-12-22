package com.api.tests.E2ETests;


import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.api.automation.models.Address;
import com.api.automation.models.RegisterRequest;
import com.api.automation.models.RegisterResponse;
import com.api.automation.models.LoginRequest;
import com.api.automation.models.LoginResponse;
import com.api.automation.models.CartCreateResponse;
import com.api.automation.models.CartItemRequest;
import com.api.automation.models.InvoiceRequest;
import com.api.automation.models.InvoiceResponse;
import com.api.automation.services.UserService;
import com.api.automation.services.AuthService;
import com.api.automation.services.ProductService;
import com.api.automation.services.CartService;
import com.api.automation.services.InvoiceService;

import io.restassured.response.Response;

public class E2ETests {

    @Test
    public void verifyCompletePurchaseFlow() {

        // ==========================================
        // STEP 1: REGISTER A NEW USER
        // ==========================================

        String email = "e2e_"
                + UUID.randomUUID().toString().replace("-", "")
                + "@example.com";

        String password = "TShop!A9#"
                + UUID.randomUUID().toString().replace("-", "");

        Address address = new Address(
                "Constanze-Auer-Straße 1",
                "Nordhorn",
                "Schleswig-Holstein",
                "DE",
                "10117"
        );

        RegisterRequest registerRequest = new RegisterRequest(
                "E2E",
                "Tester",
                email,
                password,
                "1995-05-15",
                "9876543210",
                address
        );

        UserService userService = new UserService();

        Response registerResponse =
                userService.registerUser(registerRequest);

        Assert.assertEquals(
                registerResponse.statusCode(),
                201,
                "User registration failed: "
                        + registerResponse.asString()
        );

        RegisterResponse registeredUser =
                registerResponse.as(RegisterResponse.class);

        Assert.assertNotNull(
                registeredUser.getId(),
                "Registered user ID is missing"
        );

        System.out.println("STEP 1 PASSED: User registered");


        // ==========================================
        // STEP 2: LOGIN AND GET ACCESS TOKEN
        // ==========================================

        LoginRequest loginRequest =
                new LoginRequest(email, password);

        Response loginResponse =
                AuthService.login(loginRequest);

        Assert.assertEquals(
                loginResponse.statusCode(),
                200,
                "Login failed: " + loginResponse.asString()
        );

        LoginResponse loggedInUser =
                loginResponse.as(LoginResponse.class);

        String accessToken = loggedInUser.getAccessToken();

        Assert.assertNotNull(
                accessToken,
                "Access token is missing"
        );

        Assert.assertFalse(
                accessToken.isBlank(),
                "Access token is blank"
        );

        System.out.println("STEP 2 PASSED: User logged in");


        // ==========================================
        // STEP 3: GET A PRODUCT
        // ==========================================

        ProductService productService = new ProductService();

        Response productResponse =
                productService.getAllProducts();

        Assert.assertEquals(
                productResponse.statusCode(),
                200,
                "Unable to retrieve products"
        );

        String productId =
                productResponse.jsonPath()
                        .getString("data[0].id");

        Assert.assertNotNull(
                productId,
                "Product ID is missing"
        );

        System.out.println("STEP 3 PASSED: Product retrieved");


        // ==========================================
        // STEP 4: CREATE CART AND ADD PRODUCT
        // ==========================================

        CartService cartService = new CartService();

        Response createCartResponse =
                cartService.createCart();

        Assert.assertEquals(
                createCartResponse.statusCode(),
                201,
                "Cart creation failed: "
                        + createCartResponse.asString()
        );

        CartCreateResponse createdCart =
                createCartResponse.as(CartCreateResponse.class);

        String cartId = createdCart.getId();

        Assert.assertNotNull(
                cartId,
                "Cart ID is missing"
        );

        CartItemRequest cartItemRequest =
                new CartItemRequest(productId, 1);

        Response addItemResponse =
                cartService.addItemToCart(cartId, cartItemRequest);

        Assert.assertEquals(
                addItemResponse.statusCode(),
                200,
                "Adding product to cart failed: "
                        + addItemResponse.asString()
        );

        System.out.println("STEP 4 PASSED: Product added to cart");


        // ==========================================
        // STEP 5: CHECKOUT AND CREATE INVOICE
        // ==========================================

        InvoiceRequest invoiceRequest = new InvoiceRequest();

        invoiceRequest.setBillingStreet("Constanze-Auer-Straße 1");
        invoiceRequest.setBillingCity("Nordhorn");
        invoiceRequest.setBillingState("Schleswig-Holstein");
        invoiceRequest.setBillingCountry("DE");
        invoiceRequest.setBillingPostalCode("10117");
        invoiceRequest.setPaymentMethod("cash-on-delivery");
        invoiceRequest.setPaymentDetails(new HashMap<>());
        invoiceRequest.setCartId(cartId);

        InvoiceService invoiceService = new InvoiceService();

        Response invoiceResponse =
                invoiceService.createInvoice(
                        invoiceRequest,
                        accessToken
                );

        Assert.assertEquals(
                invoiceResponse.statusCode(),
                201,
                "Checkout failed: " + invoiceResponse.asString()
        );

        InvoiceResponse createdInvoice =
                invoiceResponse.as(InvoiceResponse.class);

        String invoiceId = createdInvoice.getId();

        Assert.assertNotNull(
                invoiceId,
                "Invoice ID is missing"
        );

        Assert.assertNotNull(
                createdInvoice.getInvoiceNumber(),
                "Invoice number is missing"
        );

        Assert.assertNotNull(
                createdInvoice.getTotal(),
                "Invoice total is missing"
        );

        System.out.println("STEP 5 PASSED: Checkout completed");


        // ==========================================
        // STEP 6: RETRIEVE AND VERIFY INVOICE
        // ==========================================

        Response getInvoiceResponse =
                invoiceService.getInvoice(
                        invoiceId,
                        accessToken
                );

        Assert.assertEquals(
                getInvoiceResponse.statusCode(),
                200,
                "Unable to retrieve invoice: "
                        + getInvoiceResponse.asString()
        );

        InvoiceResponse retrievedInvoice =
                getInvoiceResponse.as(InvoiceResponse.class);

        Assert.assertEquals(
                retrievedInvoice.getId(),
                invoiceId,
                "Invoice ID mismatch"
        );

        Assert.assertEquals(
                retrievedInvoice.getInvoiceNumber(),
                createdInvoice.getInvoiceNumber(),
                "Invoice number mismatch"
        );

        Assert.assertEquals(
                retrievedInvoice.getTotal(),
                createdInvoice.getTotal(),
                "Invoice total mismatch"
        );

        Assert.assertNotNull(
                retrievedInvoice.getInvoiceLines(),
                "Invoice lines are missing"
        );

        Assert.assertFalse(
                retrievedInvoice.getInvoiceLines().isEmpty(),
                "Invoice contains no products"
        );

        System.out.println("STEP 6 PASSED: Invoice verified");

        System.out.println("==================================");
        System.out.println("E2E PURCHASE FLOW COMPLETED!");
        System.out.println("Registered Email: " + email);
        System.out.println("Product ID: " + productId);
        System.out.println("Invoice Number: "
                + retrievedInvoice.getInvoiceNumber());
        System.out.println("Invoice Total: "
                + retrievedInvoice.getTotal());
        System.out.println("==================================");
    }
}

