
package com.api.tests.checkout;

import java.util.HashMap;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.api.automation.clients.RequestSpec;
import com.api.automation.models.CartCreateResponse;
import com.api.automation.models.CartItemRequest;
import com.api.automation.models.InvoiceRequest;
import com.api.automation.models.InvoiceResponse;
import com.api.automation.services.CartService;
import com.api.automation.services.InvoiceService;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class InvoiceTests {

    private InvoiceService invoiceService;
    private CartService cartService;

    private String cartId;
    private String productId;

    @BeforeMethod
    public void setUp() {

        invoiceService = new InvoiceService();
        cartService = new CartService();

        // Get a valid product ID
        Response productResponse =
                given()
                    .spec(RequestSpec.getRequestSpec())
                .when()
                    .get("/products");

        Assert.assertEquals(productResponse.statusCode(), 200);

        productId = productResponse
                .jsonPath()
                .getString("data[0].id");

        Assert.assertNotNull(productId);

        // Create a new cart
        Response cartResponse =
                cartService.createCart();

        Assert.assertEquals(cartResponse.statusCode(), 201);

        CartCreateResponse createdCart =
                cartResponse.as(CartCreateResponse.class);

        cartId = createdCart.getId();

        Assert.assertNotNull(cartId);

        // Add a product to the cart
        CartItemRequest itemRequest =
                new CartItemRequest(productId, 1);

        Response addResponse =
                cartService.addItemToCart(cartId, itemRequest);

        Assert.assertEquals(
                addResponse.statusCode(),
                200,
                "Unable to add product to cart: "
                        + addResponse.asString()
        );
    }

    // Prepare checkout request
    private InvoiceRequest createInvoiceRequest() {

        InvoiceRequest request = new InvoiceRequest();

        request.setBillingStreet("Constanze-Auer-Straße 1");
        request.setBillingCity("Nordhorn");
        request.setBillingState("Schleswig-Holstein");
        request.setBillingCountry("DE");
        request.setBillingPostalCode("10117");

        request.setPaymentMethod("cash-on-delivery");

        Map<String, Object> paymentDetails = new HashMap<>();
        request.setPaymentDetails(paymentDetails);

        request.setCartId(cartId);

        return request;
    }

    // Test 1: Successful checkout
    @Test
    public void verifyCheckoutCreatesInvoice() {

        InvoiceRequest request =
                createInvoiceRequest();

        Response response =
                invoiceService.createInvoice(request);

        Assert.assertEquals(
                response.statusCode(),
                201,
                "Checkout failed: " + response.asString()
        );

        InvoiceResponse invoice =
                response.as(InvoiceResponse.class);

        Assert.assertNotNull(invoice.getId());
        Assert.assertNotNull(invoice.getInvoiceNumber());
        Assert.assertNotNull(invoice.getTotal());
        Assert.assertNotNull(invoice.getStatus());

        System.out.println(
                "Invoice created: " + invoice.getInvoiceNumber()
        );
    }

    // Test 2: Retrieve invoice details
    @Test
    public void verifyGetInvoiceDetails() {

        Response checkoutResponse =
                invoiceService.createInvoice(
                        createInvoiceRequest()
                );

        Assert.assertEquals(
                checkoutResponse.statusCode(),
                201,
                checkoutResponse.asString()
        );

        InvoiceResponse createdInvoice =
                checkoutResponse.as(InvoiceResponse.class);

        String invoiceId = createdInvoice.getId();

        Response getResponse =
                invoiceService.getInvoice(invoiceId);

        Assert.assertEquals(
                getResponse.statusCode(),
                200,
                getResponse.asString()
        );

        InvoiceResponse invoice =
                getResponse.as(InvoiceResponse.class);

        Assert.assertEquals(invoice.getId(), invoiceId);

        Assert.assertNotNull(invoice.getInvoiceNumber());
        Assert.assertNotNull(invoice.getBillingStreet());
        Assert.assertNotNull(invoice.getTotal());

        Assert.assertNotNull(invoice.getInvoiceLines());
        Assert.assertFalse(invoice.getInvoiceLines().isEmpty());

        Assert.assertEquals(
                invoice.getInvoiceLines().get(0).getProductId(),
                productId
        );
    }

    // Test 3: Retrieve all invoices
    @Test
    public void verifyGetAllInvoices() {

        Response response =
                invoiceService.getAllInvoices();

        Assert.assertEquals(
                response.statusCode(),
                200,
                response.asString()
        );

        Assert.assertNotNull(
                response.jsonPath().get("data")
        );
    }

    // Test 4: Checkout without authentication
    @Test
    public void verifyCheckoutWithoutToken() {

        InvoiceRequest request =
                createInvoiceRequest();

        Response response =
                invoiceService.createInvoiceWithoutToken(request);

        Assert.assertEquals(
                response.statusCode(),
                401,
                response.asString()
        );
    }

    // Test 5: Checkout with missing required fields
    @Test
    public void verifyCheckoutWithInvalidData() {

        InvoiceRequest request =
                new InvoiceRequest();

        Response response =
                invoiceService.createInvoice(request);

        Assert.assertEquals(
                response.statusCode(),
                422,
                response.asString()
        );
    }

    // Test 6: Retrieve invoice with invalid ID
    @Test
    public void verifyGetInvalidInvoice() {

        Response response =
                invoiceService.getInvoice(
                        "invalid-invoice-id-999999"
                );

        Assert.assertEquals(
                response.statusCode(),
                404,
                response.asString()
        );
    }

    // Test 7: Retrieve invoice without authentication
    @Test
    public void verifyGetInvoiceWithoutToken() {

        Response response =
                invoiceService.getInvoiceWithoutToken(
                        "invalid-invoice-id-999999"
                );

        Assert.assertEquals(
                response.statusCode(),
                401,
                response.asString()
        );
    }
    
    @Test
    public void verifyPostcodeLookup() {

        Response response =
                given()
                    .spec(RequestSpec.getRequestSpec())
                    .queryParam("country", "DE")
                    .queryParam("postcode", "10117")
                    .queryParam("house_number", "1")
                .when()
                    .get("/postcode-lookup");

        System.out.println("Lookup status: " + response.statusCode());
        System.out.println("Lookup response: " + response.asString());

        Assert.assertEquals(response.statusCode(), 200);
    }
    
    @Test
    public void verifyInvoiceResponseSchema() {

        Response response =
                invoiceService.createInvoice(createInvoiceRequest());

        Assert.assertEquals(
                response.statusCode(),
                201,
                "Invoice creation failed: " + response.asString()
        );

        response.then()
                .assertThat()
                .body(matchesJsonSchemaInClasspath(
                        "schemas/invoice-schema.json"
                ));

        System.out.println(
                "Invoice JSON Schema validation passed!"
        );
    }
}
