package com.gersimuca.erp.api.external.nagerdate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gersimuca.erp.api.external.nagerdate.config.NagerdateApiClient;
import com.gersimuca.model.external.nagerdate.CountryInfoWithBordersDto;
import com.gersimuca.model.external.nagerdate.CountryV3Dto;
import feign.FeignException;
import java.util.List;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
@Disabled
class NagerdateServiceTest {
  @Mock private NagerdateApiClient apiClient;
  @InjectMocks private NagerdateService service;

  @Test
  void apiV3AvailableCountriesGet_shouldReturnResponse_whenJsonResponse() {
    ResponseEntity<List<CountryV3Dto>> response =
        ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .body(NagerdateResponseTestData.availableCountries());
    when(apiClient.apiV3AvailableCountriesGet()).thenReturn(response);
    var result = service.apiV3AvailableCountriesGet();
    assertThat(result).isSameAs(response);
  }

  @Test
  void apiV3AvailableCountriesGet_shouldThrow_whenContentTypeIsNotJson() {
    ResponseEntity<List<CountryV3Dto>> response =
        ResponseEntity.ok()
            .contentType(MediaType.TEXT_PLAIN)
            .body(NagerdateResponseTestData.availableCountries());
    when(apiClient.apiV3AvailableCountriesGet()).thenReturn(response);
    assertThatThrownBy(() -> service.apiV3AvailableCountriesGet())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Unexpected error calling external API")
        .hasRootCauseMessage(
            "Invalid Content-Type from API: text/plain (expected application/json)");
  }

  @Test
  void apiV3AvailableCountriesGet_shouldThrow_whenContentTypeIsMissing() {
    ResponseEntity<List<CountryV3Dto>> response =
        ResponseEntity.ok().body(NagerdateResponseTestData.availableCountries());
    when(apiClient.apiV3AvailableCountriesGet()).thenReturn(response);
    assertThatThrownBy(() -> service.apiV3AvailableCountriesGet())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Unexpected error calling external API")
        .hasRootCauseInstanceOf(IllegalStateException.class);
  }

  @Test
  void apiV3AvailableCountriesGet_shouldThrow_whenStatusIsNot2xx() {
    ResponseEntity<List<CountryV3Dto>> response =
        ResponseEntity.status(500).contentType(MediaType.APPLICATION_JSON).body(List.of());
    when(apiClient.apiV3AvailableCountriesGet()).thenReturn(response);
    assertThatThrownBy(() -> service.apiV3AvailableCountriesGet())
        .isInstanceOf(IllegalStateException.class)
        .hasStackTraceContaining("API call failed with status");
  }

  @Test
  void apiV3AvailableCountriesGet_shouldWrapFeignException() {
    FeignException feignException = mock(FeignException.class);
    when(feignException.contentUTF8()).thenReturn("upstream failure");
    when(apiClient.apiV3AvailableCountriesGet()).thenThrow(feignException);
    assertThatThrownBy(() -> service.apiV3AvailableCountriesGet())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("External API call failed: upstream failure")
        .hasCauseInstanceOf(FeignException.class);
  }

  @Test
  void apiV3AvailableCountriesGet_shouldWrapUnexpectedException() {
    when(apiClient.apiV3AvailableCountriesGet()).thenThrow(new RuntimeException("boom"));
    assertThatThrownBy(() -> service.apiV3AvailableCountriesGet())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Unexpected error calling external API")
        .hasRootCauseMessage("boom");
  }

  @Test
  void apiV3CountryInfoCountryCodeGet_shouldDelegateToClient() {
    ResponseEntity<CountryInfoWithBordersDto> response =
        ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).build();
    when(apiClient.apiV3CountryInfoCountryCodeGet("DE")).thenReturn(response);
    var result = service.apiV3CountryInfoCountryCodeGet("DE");
    assertThat(result).isSameAs(response);
    verify(apiClient).apiV3CountryInfoCountryCodeGet("DE");
  }
}
