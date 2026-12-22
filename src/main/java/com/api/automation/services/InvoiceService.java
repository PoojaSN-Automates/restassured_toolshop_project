
package com.api.automation.services;

import com.api.automation.clients.RequestSpec;
import com.api.automation.models.InvoiceRequest;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class InvoiceService {

    // Checkout: create a new invoice
    public Response createInvoice(InvoiceRequest request) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .auth()
                    .oauth2(AuthService.getAccessToken())
                    .body(request)
                .when()
                    .post("/invoices");
    }

    // Retrieve invoice by ID
    public Response getInvoice(String invoiceId) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .auth()
                    .oauth2(AuthService.getAccessToken())
                .when()
                    .get("/invoices/" + invoiceId);
    }

    // Retrieve all invoices
    public Response getAllInvoices() {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .auth()
                    .oauth2(AuthService.getAccessToken())
                .when()
                    .get("/invoices");
    }

    // Checkout without authentication - negative test
    public Response createInvoiceWithoutToken(
            InvoiceRequest request) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .body(request)
                .when()
                    .post("/invoices");
    }

    // Retrieve invoice without authentication
    public Response getInvoiceWithoutToken(String invoiceId) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                .when()
                    .get("/invoices/" + invoiceId);
    }
    
    public Response createInvoice(
            InvoiceRequest request,
            String accessToken) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .auth()
                    .oauth2(accessToken)
                    .body(request)
                .when()
                    .post("/invoices");
    }


    public Response getInvoice(
            String invoiceId,
            String accessToken) {

        return given()
                    .spec(RequestSpec.getRequestSpec())
                    .auth()
                    .oauth2(accessToken)
                .when()
                    .get("/invoices/" + invoiceId);
    }	
}
