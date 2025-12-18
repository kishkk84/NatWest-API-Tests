package com.natwest.apitest.clients;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import static io.restassured.RestAssured.given;

@Component
@AllArgsConstructor
public class ApiClient {

    private final RequestSpecification defaultSpec;

    public Response post(String endpoint, Object body) {
        return post(endpoint, null, body);
    }

    public Response post(String endpoint, String rawBody) {
        return post(endpoint, null, rawBody);
    }

    public Response post(String endpoint, String token, Object body) {
        var request = given()
                .spec(defaultSpec)
                .body(body);

        if (token != null) {
            request.header("Authorization", "Bearer " + token);
            request.header("Accept", "*/*");
        }

        return request
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }

    public Response get(String endpoint) {
        return given()
                .spec(defaultSpec)
                .get(endpoint)
                .then()
                .extract()
                .response();
    }

    public Response getWithPathParam(String endpoint, String pathParamName, String pathParamValue) {
        return given()
                .spec(defaultSpec)
                .pathParam(pathParamName, pathParamValue)
                .get(endpoint)
                .then()
                .extract()
                .response();
    }

    public Response deleteWithPathParam(String endpoint, String pathParamName, String pathParamValue) {
        return given()
                .spec(defaultSpec)
                .pathParam(pathParamName, pathParamValue)
                .delete(endpoint)
                .then()
                .extract()
                .response();
    }
}
