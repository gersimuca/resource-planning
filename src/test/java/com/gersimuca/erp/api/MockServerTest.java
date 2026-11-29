package com.gersimuca.erp.api;

import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;
import static org.mockserver.model.Parameter.param;
import static org.mockserver.model.ParameterBody.params;

import com.gersimuca.erp.api.external.nagerdate.NagerdateResponseTestData;
import org.junit.jupiter.api.BeforeEach;
import org.mockserver.client.MockServerClient;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.model.HttpResponse;
import org.mockserver.model.MediaType;
import org.mockserver.model.ParameterBody;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

public abstract class MockServerTest {
  protected static final String TOKEN_PATH = "/token";
  protected static final String AVAILABLE_COUNTRIES_PATH = "/api/v3/AvailableCountries";
  protected static final String COUNTRY_INFO_PATH = "/api/v3/CountryInfo/";
  protected static final String CLIENT_ID = "erp";
  protected static final String USERNAME = "admin";

  /** Token endpoint answers 200 with a valid token. */
  protected static final String VALID_PASSWORD = "admin";

  /** Token endpoint answers 200 with an empty body. */
  protected static final String EMPTY_TOKEN_PASSWORD = "invalid";

  /** Token endpoint answers 400. */
  protected static final String BAD_REQUEST_PASSWORD = "exception";

  private static final ClientAndServer MOCK_SERVER = ClientAndServer.startClientAndServer(0);

  static {
    Runtime.getRuntime().addShutdownHook(new Thread(MOCK_SERVER::stop));
  }

  @DynamicPropertySource
  static void registerMockServerProperties(DynamicPropertyRegistry registry) {
    String baseUrl = "http://localhost:" + MOCK_SERVER.getPort();
    registry.add("feign.client.nagerdate.url", () -> baseUrl);
    registry.add(
        "spring.security.oauth2.client.provider.nagerdate.token-uri", () -> baseUrl + TOKEN_PATH);
  }

  /** Client for adding expectations and verifying the requests the application sent. */
  protected static MockServerClient mockServer() {
    return MOCK_SERVER;
  }

  /** Form body of the OAuth2 password grant. Order and extra form fields do not matter. */
  protected static ParameterBody tokenRequestBody(String password) {
    return params(
        param("grant_type", "password"),
        param("client_id", CLIENT_ID),
        param("username", USERNAME),
        param("password", password));
  }

  @BeforeEach
  protected void resetMockServer() {
    MOCK_SERVER.reset();
    mockTokenEndpoint();
    mockNagerdateEndpoints();
  }

  private static void mockTokenEndpoint() {
    mockTokenRequest(
        VALID_PASSWORD,
        response()
            .withBody(NagerdateResponseTestData.TOKEN_RESPONSE_JSON)
            .withContentType(MediaType.APPLICATION_JSON)
            .withStatusCode(200));
    mockTokenRequest(EMPTY_TOKEN_PASSWORD, response().withStatusCode(200));
    mockTokenRequest(BAD_REQUEST_PASSWORD, response().withStatusCode(400));
  }

  private static void mockTokenRequest(String password, HttpResponse tokenResponse) {
    MOCK_SERVER
        .when(
            request().withMethod("POST").withPath(TOKEN_PATH).withBody(tokenRequestBody(password)))
        .respond(tokenResponse);
  }

  private static void mockNagerdateEndpoints() {
    mockAuthenticatedGet(
        AVAILABLE_COUNTRIES_PATH, 200, NagerdateResponseTestData.AVAILABLE_COUNTRIES_JSON);
    mockAuthenticatedGet(
        COUNTRY_INFO_PATH + "DE", 200, NagerdateResponseTestData.COUNTRY_INFO_DE_JSON);
    mockAuthenticatedGet(COUNTRY_INFO_PATH + "XX", 404, NagerdateResponseTestData.NOT_FOUND_JSON);
  }

  /** only answers when the token from /token is presented. */
  private static void mockAuthenticatedGet(String path, int statusCode, String json) {
    MOCK_SERVER
        .when(
            request()
                .withMethod("GET")
                .withPath(path)
                .withHeader("Authorization", "Bearer " + NagerdateResponseTestData.ACCESS_TOKEN))
        .respond(
            response()
                .withBody(json)
                .withContentType(MediaType.APPLICATION_JSON)
                .withStatusCode(statusCode));
  }
}
