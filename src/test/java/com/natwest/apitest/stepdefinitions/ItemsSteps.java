package com.natwest.apitest.stepdefinitions;

import com.natwest.apitest.clients.ApiClient;
import com.natwest.apitest.model.Item;
import com.natwest.apitest.model.ItemData;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.security.InvalidParameterException;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static java.util.Collections.emptyMap;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class ItemsSteps {

    @Autowired
    private ApiClient apiClient;

    @Value("${restful.api.addObject}")
    private String addObject;


    @Value("${restful.api.listAllObjects}")
    private String listAllObjects;

    @Value("${restful.api.getAnObject}")
    private String getAnObject;

    @Value("${restful.api.deleteAnObject}")
    private String deleteAnObject;

    private Response response;

    private Item item;
    private ItemData itemData;
    private String id;
    private String invalidJson = null;

    @Given("I have access to restful api system")
    public void iHaveAccessToRestfulApiSystem() {
        response = apiClient.get("/");
        aResponseCodeIsReturned(response.getStatusCode());
    }

    @Given("a {string} item is created")
    public void aItemIsCreated(String name) {
        item = Item.builder()
                .name(name)
                .build();
    }

    @And("is a {string} CPU model")
    public void isACPUModel(String cpuModel) {
        itemData = ItemData.builder()
                .cpuModel(cpuModel)
                .build();
    }

    @And("has a price of {string}")
    public void hasAPriceOf(String price) {
        itemData = itemData.toBuilder()
                .year(Year.now().minusYears(1).getValue())
                .price(Double.parseDouble(price))
                .build();
    }

    @When("^the request to (add|delete) the item is made$")
    public void theRequestToActionTheItemIsMade(String action) {
        switch (action) {

            case "add" -> {
                if (item == null || item.getName() == null || item.getName().isBlank()) {
                    response = apiClient.post(addObject, invalidJson);
                } else {
                    response = apiClient.post(
                            addObject,
                            Item.builder()
                                    .name(item.getName())
                                    .data(itemData)
                                    .build()
                    );
                }
            }

            case "delete" -> response = apiClient.deleteWithPathParam(deleteAnObject, "id", id);

            default -> throw new InvalidParameterException("Invalid action");
        }
    }

    @Then("a {int} response code is returned")
    public void aResponseCodeIsReturned(int statusCode) {
        assertThat(response.getStatusCode(), equalTo(statusCode));
    }

    @And("a {string} is created")
    public void aIsCreated(String name) {
        JsonPath body = response.jsonPath();
        assertThat(body.getString("name"), equalTo(name));
    }

    @When("I request the list of items using the parameter {string}")
    public void iRequestTheListOfItemsUsingTheParameter(String validInvalid) {
        if (validInvalid == null || validInvalid.isEmpty()) {
            throw new InvalidParameterException(validInvalid);
        } else if (validInvalid.equals("valid")) {
            response = apiClient.get(listAllObjects);
        } else if (validInvalid.equals("invalid")) {
            response = apiClient.get("/object");
        }
    }

    @Then("I should receive a response with status code {string}")
    public void iShouldReceiveAResponseWithStatusCode(String expectedStatusCode) {
        aResponseCodeIsReturned(Integer.parseInt(expectedStatusCode));
    }

    @And("^the response should (contain|not contain|show) \"([^\"]*)\"$")
    public void theResponseShould(String expectation, String expectedResult) {
        JsonPath jsonPath = response.jsonPath();
        switch (expectation) {
            case "contain" -> {
                if (expectedResult.contains("deleted") || expectedResult.contains("doesn't exist")) {
                    String key = expectedResult.contains("deleted") ? "message" : "error";
                    assertThat(jsonPath.get(key), containsString(expectedResult));
                } else {
                    assertThat(jsonPath.get("name"), equalTo(expectedResult));
                }
            }
            case "not contain" -> assertThat(jsonPath.get("name"), not(equalTo(expectedResult)));
            case "show" -> {
                if ("the list of items".equalsIgnoreCase(expectedResult)) {
                    assertValidItemList(jsonPath);
                } else {
                    assertThat(jsonPath.getString("error"), is(expectedResult));
                }
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported expectation: " + expectation
            );
        }
    }

    private void assertValidItemList(JsonPath jsonPath) {
        List<Map<String, Object>> objects = jsonPath.getList("$");
        for (Map<String, Object> obj : objects) {
            assertThat(obj, hasKey("id"));
            assertThat(obj, hasKey("name"));
            Object dataObj = obj.get("data");
            if (dataObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) dataObj;
                assertThat(data, not(emptyMap()));
            }
        }
    }


    @Given("an item exists with name {string}")
    public void anItemExistsWithName(String itemName) {
        response = apiClient.get(listAllObjects);
        JsonPath jsonPath = response.jsonPath();

        String existingId = jsonPath.getString(
                "find { it.name == '" + itemName + "' }.id"
        );

        if (existingId != null) {
            id = existingId;
        } else if (!itemName.equalsIgnoreCase("invalid") && !itemName.equalsIgnoreCase("Non Existing Item")) {
            item = Item.builder()
                    .name(itemName)
                    .data(ItemData.builder()
                            .year(Year.now().minusYears(3).getValue())
                            .price(1789.99)
                            .cpuModel("Intel Core i5")
                            .hardDiskSize("2TB")
                            .build())
                    .build();

            response = apiClient.post(addObject, item);
            id = response.jsonPath().getString("id");
        } else {
            id = UUID.randomUUID().toString();
        }
    }

    @When("the request to get the item by id is made")
    public void theRequestToGetTheItemByIdIsMade() {
        if (id == null) {
            response = apiClient
                    .get("/objects/null");
        } else {
            response = apiClient
                    .getWithPathParam(getAnObject, "id", id);
        }
    }

    @Given("an item creation request with name {string}, CPU {string}, and price {string}")
    public void anItemCreationRequestWithNameCPUAndPrice(String name, String cpu, String price) {

        String template = """
                {
                   "name": %s,
                   "data": {
                      "year": 2019,
                      "price": %s,
                      "CPU model": %s,
                      "Hard disk size": "1 TB"
                   }
                }
                """;

        String nameValue = "null".equals(name) ? "" : "\"" + name + "\"";
        String cpuValue = "null".equals(cpu) ? "" : cpu;
        String priceValue = "abc".equals(price) ? "abc" : price;

        invalidJson = String.format(template, nameValue, priceValue, cpuValue);
    }

    @And("an error message should be returned")
    public void anErrorMessageShouldBeReturned() {
        JsonPath body = response.jsonPath();
        assertThat(body.getString("error"), containsString("400 Bad Request."));
    }
}
