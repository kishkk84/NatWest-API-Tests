package com.natwest.apitest.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RestAssuredConfig {

    @Value("${restful.api.baseUrl}")
    private String apiBaseUrl;

    @Bean
    public RequestSpecification defaultRequestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(apiBaseUrl)
                .setContentType(ContentType.JSON)
                .addHeader("Accept", "*/*")
                .setRelaxedHTTPSValidation()
                //.log(LogDetail.ALL)
                .build();
    }
}
