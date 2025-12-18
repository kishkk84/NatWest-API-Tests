# Test {REST-API} Ready to Use system using Java, Spring Boot, Rest Assured & Cucumber

This repository is designed to test the RESTful APIs of
the [Real REST API](https://restful-api.dev/) .
It validates the API endpoints by performing CRUD operations and asserting the responses using automated tests.

## Technologies

- Java 21
- Springboot
- Rest Assured
- Gradle
- Cucumber
- Lombok

## Restful APIs & Endpoints

All API tests in this project are based on the LMS endpoints documented
at: [API Docs](https://restful-api.dev/)

## Test scenarios

The test suite includes various scenarios to validate key API functionalities:

- Positive scenarios
- Negative scenarios
- Authentication scenarios
- Response validation (status codes, bodies, messages, etc.)

## Running the tests

You can run the tests using any of the following methods:

### Option 1: From Terminal

- This runs all tests and generates the report. <br>
  ```./gradlew --info clean test generateCucumberHtmlReport```

### Option 2: From IntelliJ

- Right-click on a scenario in any .feature file and select Run Scenario
- OR right-click the TestRunner class and choose Run TestRunner

## Viewing the Test Report

Once tests are complete, you can view the report at: <br>
```root/build/reports/cucumber-report/cucumber-html-reports/overview-features.html``` <br>
Open `overview-features.html` in your browser to see a clean breakdown of passed/failed scenarios.

## Areas of improvement

- Some methods can be further refactored for better modularity and reuse.
- Consider integrating more advanced reporting tools like Extent Reports or Allure Reports for enhanced clarity and
  visuals.
- CI Integration is pending — a pipeline file should be added to support test execution in CI tool.