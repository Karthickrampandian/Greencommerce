package tests;

import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ApiTests {

    @Test
    public void getUsers()
    {
        given().
                baseUri("https://reqres.in")
                .when()
                .get("/api/users/2")
                .then()
                .statusCode(200)
                .body("data.email",containsString("@reqres.in"));

        Response response =  given().
                baseUri("https://reqres.in")
                .when()
                .get("/api/users/2");

        System.out.println(response.getBody().asString());

        String email = response.jsonPath().getString("data.email");
        System.out.println(email);
    }

    @Test
    public void getToken()
    {
        Response loginResponse = given()
                .contentType("application/json")
                .body("{ \"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\" }")
                .when()
                .post("https://reqres.in/api/login");
        System.out.println(loginResponse.getBody().asString());
        String token = loginResponse.jsonPath().getString("token");

        System.out.println(token);
        // Step 2: Use token in header
        Response getresponse = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("https://reqres.in/api/users/2");
        System.out.println(getresponse.getBody().asString());


    }
}
