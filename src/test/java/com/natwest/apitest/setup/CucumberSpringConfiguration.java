package com.natwest.apitest.setup;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@TestPropertySource(locations = {
        "classpath:application.yaml",
        "classpath:endpoints.yaml"
})
public class CucumberSpringConfiguration {
}
