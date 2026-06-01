package com.pm.integration_tests;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

import java.util.List;
import java.util.Map;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

//Run as -> Junit test
public class PatientIntegrationTest {
  @BeforeAll
  static void setUp(){
    RestAssured.baseURI = "http://localhost:4004";
  }

  @Test
  public void shouldReturnPatientsWithValidToken () {
    String loginPayload = """
          {
            "email": "testuser@test.com",
            "password": "password123"
          }
        """;

    String token = given()
        .contentType("application/json")
        .body(loginPayload)
        .when()
        .post("/auth/login")
        .then()
        .statusCode(200)
        .extract()
        .jsonPath()
        .get("token");

    List<Map<String, Object>> patientList = given()
        .header("Authorization", "Bearer " + token)
        .when()
        .get("/api/patients")
        .then()
        .statusCode(200)
        .body("patients", notNullValue())
        .extract()
        .jsonPath()
        .getList("$");;
        
        System.out.println("\n>>> [INTEGRATION TEST SUCCESS] Received " + patientList.size() + " patients via API Gateway:");
        patientList.forEach(patient -> 
            System.out.println("    -> Patient Profile: [ID=" + patient.get("id") + " | Name=" + patient.get("name") + " | Email=" + patient.get("email") + "]")
        );
        System.out.println();
  }
}