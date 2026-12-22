
package com.api.tests.auth;

import java.util.UUID;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.api.automation.models.Address;
import com.api.automation.models.LoginRequest;
import com.api.automation.models.LoginResponse;
import com.api.automation.models.RegisterRequest;
import com.api.automation.models.RegisterResponse;

import com.api.automation.services.AuthService;
import com.api.automation.services.UserService;

import io.restassured.response.Response;

public class AuthTests {

    UserService userService = new UserService();

    // TC_AUTH_001 - Register a new user

@Test
public void verifyUserRegistration() {

    // Generate unique email
    String uniqueEmail =
            "testuser_" + UUID.randomUUID()
            + "@example.com";

    // Generate unique password
    String uniquePassword =
            "TShop!A9#"
            + UUID.randomUUID().toString().replace("-", "");

    Address address = new Address(
            "123 Test Street",
            "Berlin",
            "Berlin",
            "Germany",
            "10115"
    );

    RegisterRequest request = new RegisterRequest(
            "Test",
            "Automation",
            uniqueEmail,
            uniquePassword,
            "1995-05-15",
            "5551234567",
            address
    );

    Response response =
            userService.registerUser(request);

    // Validate status code
    Assert.assertEquals(response.statusCode(), 201,
            "User registration should return 201. Response: "
            + response.asString());

    // Deserialize response
    RegisterResponse registerResponse =
            response.as(RegisterResponse.class);

    // Validate response fields
    Assert.assertNotNull(registerResponse.getId(),
            "Registered user ID should not be null");

    Assert.assertEquals(
            registerResponse.getEmail(),
            uniqueEmail);

    Assert.assertEquals(
            registerResponse.getFirstName(),
            "Test");

    System.out.println("User registered successfully!");

    System.out.println("Registered email: "
            + registerResponse.getEmail());
}


    // TC_AUTH_002 - Login with valid credentials
    @Test
    public void verifyLoginWithValidCredentials() {

        String email = System.getenv("TOOLSHOP_EMAIL");
        String password = System.getenv("TOOLSHOP_PASSWORD");

        Assert.assertNotNull(email,
                "TOOLSHOP_EMAIL must be configured");

        Assert.assertNotNull(password,
                "TOOLSHOP_PASSWORD must be configured");

        LoginRequest request =
                new LoginRequest(email, password);

        Response response =
                AuthService.login(request);

        Assert.assertEquals(response.statusCode(), 200);

        LoginResponse loginResponse =
                response.as(LoginResponse.class);

        Assert.assertNotNull(loginResponse.getAccessToken());

        Assert.assertFalse(
                loginResponse.getAccessToken().isBlank());

        Assert.assertNotNull(loginResponse.getTokenType());

        System.out.println("Valid login successful!");
    }

    // TC_AUTH_003 - Login with incorrect password
    @Test
    public void verifyLoginWithWrongPassword() {

        String email = System.getenv("TOOLSHOP_EMAIL");

        Assert.assertNotNull(email,
                "TOOLSHOP_EMAIL must be configured");

        LoginRequest request =
                new LoginRequest(email, "WrongPassword@123");

        Response response =
                AuthService.login(request);

        Assert.assertEquals(response.statusCode(), 401,
                "Incorrect password should not authenticate");

        System.out.println(
                "Invalid login credentials rejected.");
    }

    // TC_AUTH_004 - Register with invalid data
    @Test
    public void verifyRegistrationWithInvalidData() {

        Address address = new Address(
                "123 Test Street",
                "Berlin",
                "Berlin",
                "Germany",
                "10115"
        );

        RegisterRequest request = new RegisterRequest(
                "Test",
                "Automation",
                "invalid-email",
                "weak",
                "1995-05-15",
                "5551234567",
                address
        );

        Response response =
                userService.registerUser(request);

        Assert.assertEquals(response.statusCode(), 422,
                "Invalid registration data should be rejected");

        System.out.println(
                "Invalid registration data rejected.");
    }

    // TC_AUTH_005 - Verify cached token generation and reuse
    @Test
    public void verifyLoginAndTokenReuse() {

        String firstToken =
                AuthService.getAccessToken();

        Assert.assertNotNull(firstToken);

        Assert.assertFalse(firstToken.isBlank());

        String secondToken =
                AuthService.getAccessToken();

        Assert.assertEquals(secondToken, firstToken,
                "Existing token should be reused");

        System.out.println(
                "Login successful and token reuse verified!");
    }
}
