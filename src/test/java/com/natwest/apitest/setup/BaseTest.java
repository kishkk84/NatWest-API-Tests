package com.natwest.apitest.setup;


import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.restassured.RestAssured;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
@Slf4j
@RequiredArgsConstructor
public class BaseTest {

    @Before(order = 0)
    public void setup() {
        log.info("Setting base URI and initializing the tests...");
    }

    @After
    public void tearDown() {
        RestAssured.reset();
    }
}
