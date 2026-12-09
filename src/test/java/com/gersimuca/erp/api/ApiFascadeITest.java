package com.gersimuca.erp.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

import ch.qos.logback.classic.Level;
import com.gersimuca.erp.AuthenticatedMvcTest;
import com.gersimuca.erp.api.external.nagerdate.NagerdateResponseTestData;
import com.gersimuca.erp.api.external.nagerdate.NagerdateService;
import com.gersimuca.erp.api.external.nagerdate.config.NagerdateOAuth2Service;
import com.gersimuca.erp.api.oauth2.OAuth2Service;
import com.gersimuca.erp.common.exception.ExternalApiError;
import com.gersimuca.erp.common.exception.ExternalApiException;
import com.gersimuca.erp.common.exception.OAuth2Exception;
import com.gersimuca.erp.common.util.LogAppender;
import com.gersimuca.erp.common.util.TestUtils;
import com.github.benmanes.caffeine.cache.Cache;
import feign.FeignException;
import feign.codec.DecodeException;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockserver.model.MediaType;
import org.mockserver.verify.VerificationTimes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

@AuthenticatedMvcTest
@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ApiFascadeITest extends MockServerTest {
  @Autowired private ApiFacade apiFacade;
  @Autowired private NagerdateService nagerdateService;
  @Autowired private NagerdateOAuth2Service nagerdateOAuth2Service;
  private LogAppender logAppender;

  @BeforeEach
  void setup() {
    ReflectionTestUtils.setField(nagerdateOAuth2Service, "clientId", CLIENT_ID);
    ReflectionTestUtils.setField(nagerdateOAuth2Service, "username", USERNAME);
    ReflectionTestUtils.setField(nagerdateOAuth2Service, "password", VALID_PASSWORD);
    clearTokenCache();
    logAppender = TestUtils.createLogAppenderForClass(OAuth2Service.class);
  }

  @Test
  void testFetchAvailableCountries() {
    var result = apiFacade.countryAvailableCountries();

    assertThat(result)
        .usingRecursiveComparison()
        .isEqualTo(NagerdateResponseTestData.availableCountries());
    logAppender.assertThatLogContainsPartial(Level.INFO, "Fetching new token");
    mockServer()
        .verify(
            request()
                .withMethod("POST")
                .withPath(TOKEN_PATH)
                .withBody(tokenRequestBody(VALID_PASSWORD)),
            VerificationTimes.once());
    mockServer()
        .verify(
            request()
                .withMethod("GET")
                .withPath(AVAILABLE_COUNTRIES_PATH)
                .withHeader("Authorization", "Bearer " + NagerdateResponseTestData.ACCESS_TOKEN),
            VerificationTimes.once());
  }

  @Test
  void testFetchAvailableCountries_reusesCachedToken() {
    apiFacade.countryAvailableCountries();
    apiFacade.countryAvailableCountries();

    mockServer().verify(request().withPath(TOKEN_PATH), VerificationTimes.once());
    mockServer().verify(request().withPath(AVAILABLE_COUNTRIES_PATH), VerificationTimes.exactly(2));
  }

  @Test
  void testFetchAvailableCountries_tokenIsNull() {
    ReflectionTestUtils.setField(nagerdateOAuth2Service, "password", EMPTY_TOKEN_PASSWORD);

    assertThatThrownBy(apiFacade::countryAvailableCountries)
        .isInstanceOf(ExternalApiException.class)
        .hasMessage(ExternalApiError.UNEXPECTED_FAILURE.format())
        .hasCauseInstanceOf(OAuth2Exception.class);

    logAppender.assertThatLogContainsPartial(Level.ERROR, "Failed to fetch access token");
    mockServer().verify(request().withPath(AVAILABLE_COUNTRIES_PATH), VerificationTimes.never());
  }

  @Test
  void testFetchAvailableCountries_tokenRequestFails() {
    ReflectionTestUtils.setField(nagerdateOAuth2Service, "password", BAD_REQUEST_PASSWORD);

    assertThatThrownBy(apiFacade::countryAvailableCountries)
        .isInstanceOf(ExternalApiException.class)
        .hasCauseInstanceOf(OAuth2Exception.class)
        .hasRootCauseInstanceOf(FeignException.BadRequest.class);

    logAppender.assertThatLogContainsPartial(
        Level.ERROR, "Failed to fetch access token: ERP - 400");
    mockServer().verify(request().withPath(AVAILABLE_COUNTRIES_PATH), VerificationTimes.never());
  }

  @Test
  void testFetchAvailableCountries_apiReturnsServerError() {
    mockServer().clear(request().withPath(AVAILABLE_COUNTRIES_PATH));
    mockServer()
        .when(request().withMethod("GET").withPath(AVAILABLE_COUNTRIES_PATH))
        .respond(response().withStatusCode(500));

    assertThatThrownBy(apiFacade::countryAvailableCountries)
        .isInstanceOf(ExternalApiException.class)
        .hasMessageStartingWith(ExternalApiError.HTTP_REQUEST_FAILED.format(500))
        .hasCauseInstanceOf(FeignException.InternalServerError.class);
  }

  @Test
  void testFetchAvailableCountries_responseIsNotJson() {
    mockServer().clear(request().withPath(AVAILABLE_COUNTRIES_PATH));
    mockServer()
        .when(request().withMethod("GET").withPath(AVAILABLE_COUNTRIES_PATH))
        .respond(
            response()
                .withBody("maintenance")
                .withContentType(MediaType.TEXT_PLAIN)
                .withStatusCode(200));

    assertThatThrownBy(apiFacade::countryAvailableCountries)
        .isInstanceOf(ExternalApiException.class)
        .hasMessage(ExternalApiError.RESPONSE_DECODE_FAILED.format())
        .hasCauseInstanceOf(DecodeException.class);
  }

  @Test
  void testFetchCountryInfo() {
    var response = nagerdateService.apiV3CountryInfoCountryCodeGet("DE");

    assertThat(response.getStatusCode().value()).isEqualTo(200);
    var country = Objects.requireNonNull(response.getBody());
    assertThat(country.getCommonName()).isEqualTo("Germany");
    assertThat(country.getOfficialName()).isEqualTo("Federal Republic of Germany");
    assertThat(country.getCountryCode()).isEqualTo("DE");
    assertThat(country.getRegion()).isEqualTo("Europe");
  }

  @Test
  void testFetchCountryInfo_unknownCountry() {
    assertThatThrownBy(() -> nagerdateService.apiV3CountryInfoCountryCodeGet("XX"))
        .isInstanceOf(ExternalApiException.class)
        .hasMessage(ExternalApiError.HTTP_REQUEST_FAILED.format(404))
        .hasCauseInstanceOf(FeignException.NotFound.class);
  }

  /** OAuth2Service caches tokens per clientId:username, so start every test without one. */
  private void clearTokenCache() {
    var cache = (Cache<?, ?>) ReflectionTestUtils.getField(nagerdateOAuth2Service, "tokenCache");
    Objects.requireNonNull(cache).invalidateAll();
  }
}
