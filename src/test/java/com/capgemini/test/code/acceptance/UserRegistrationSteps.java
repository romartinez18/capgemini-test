package com.capgemini.test.code.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.capgemini.test.code.clients.ExternalServices;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.awaitility.Awaitility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import java.time.Duration;
import java.util.Locale;
import java.util.UUID;

public class UserRegistrationSteps {
  @Autowired ExternalServices.DniValidator dniValidator;
  @Autowired ExternalServices.Notifier notifier;
  @Autowired TestRestTemplate http;
  @Autowired ObjectMapper mapper;
  @Autowired JdbcTemplate jdbc;
  @LocalServerPort int port;

  private String email;
  private String phone = "677998899";
  private String dni = "23454234W";
  private String name;
  private String role;
  private ResponseEntity<String> response;
  private long createdId;

  @Before
  public void setUpScenario() {
    email = "cucumber-" + UUID.randomUUID().toString().substring(0, 12) + "@example.test";
    name = "pablo";
    role = "admin";
    dni = "23454234W";
    reset(dniValidator, notifier);
    when(dniValidator.isValid(anyString())).thenReturn(true);
  }

  @After
  public void cleanScenarioData() {
    jdbc.update("DELETE FROM users WHERE lower(email) = lower(?)", email);
  }

  @Given("the DNI service accepts the DNI")
  public void dniAccepted() {
    when(dniValidator.isValid(anyString())).thenReturn(true);
  }

  @When("I register a user named {string} with role {string} and valid details")
  public void registerUser(String userName, String userRole) throws Exception {
    name = userName;
    role = userRole;
    response = post(json(name, email, role, dni));
  }

  @Then("the API responds with status {int} and a user id")
  public void created(int status) throws Exception {
    assertEquals(status, response.getStatusCode().value());
    JsonNode body = mapper.readTree(response.getBody());
    createdId = body.path("id").asLong();
    assertTrue(createdId > 0);
  }

  @When("I retrieve the newly registered user")
  public void retrieveUser() {
    response = http.getForEntity(baseUrl() + "/rooms/1/users/" + createdId, String.class);
  }

  @Then("the API responds with status {int} and returns that user's data")
  public void retrieved(int status) throws Exception {
    assertEquals(status, response.getStatusCode().value());
    JsonNode body = mapper.readTree(response.getBody());
    assertEquals(name, body.path("name").asText());
    assertEquals(email, body.path("email").asText());
    assertEquals(role, body.path("rol").asText());
  }

  @Then("the superadmin notification is sent with message {string}")
  public void superadminNotification(String message) {
    Awaitility.await().atMost(Duration.ofSeconds(3)).untilAsserted(() ->
        verify(notifier).notify(com.capgemini.test.code.domain.UserRole.SUPERADMIN,
            email, phone, message));
  }

  @When("I register a user with invalid {string} data")
  public void invalidData(String field) throws Exception {
    String requestName = "pablo";
    String requestEmail = email;
    String requestRole = "admin";
    String requestDni = "23454234W";
    
    switch (field) {
      case "name" -> requestName = "nombre-largo";
      case "email" -> requestEmail = "invalid-email";
      case "role" -> requestRole = "user";
      case "dni" -> {
        requestDni = "99999999W";
        when(dniValidator.isValid(requestDni)).thenReturn(false);
      }
      default -> throw new IllegalArgumentException("Unknown validation field: " + field);
    }
    
    response = post(json(requestName, requestEmail, requestRole, requestDni));
  }

  @Then("the API responds with status {int} and validation error {string}")
  public void validationError(int status, String message) throws Exception {
    assertEquals(status, response.getStatusCode().value());
    assertEquals(status, mapper.readTree(response.getBody()).path("code").asInt());
    assertEquals(message, mapper.readTree(response.getBody()).path("message").asText());
  }

  @When("I register a second user using the same email with different case")
  public void registerDuplicate() throws Exception {
    response = post(json("lucia", email.toUpperCase(Locale.ROOT), "admin", "23454235W"));
  }

  private ResponseEntity<String> post(String payload) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    
    return http.postForEntity(baseUrl() + "/rooms/1/users", new HttpEntity<>(payload, headers), String.class);
  }

  private String baseUrl() { return "http://localhost:" + port; }

  private String json(String userName, String userEmail, String userRole, String userDni) {
    return """
        {"name":"%s","email":"%s","phone":"%s","rol":"%s","dni":"%s"}
        """.formatted(userName, userEmail, phone, userRole, userDni).trim();
  }
}
