package com.gersimuca.erp.api.external.nagerdate;

import com.gersimuca.model.external.nagerdate.CountryV3Dto;
import java.util.List;

public class NagerdateResponseTestData {
  public static final String ACCESS_TOKEN = "accessToken";

  /** Keycloak style token response. expires_in is above the 60s safety margin of OAuth2Token. */
  public static final String TOKEN_RESPONSE_JSON =
      """
        {"access_token": "%s", "token_type": "Bearer", "expires_in": 300}
        """
          .formatted(ACCESS_TOKEN);

  public static final String AVAILABLE_COUNTRIES_JSON =
      """
        [
          {"countryCode": "AL", "name": "Albania"},
          {"countryCode": "DE", "name": "Germany"},
          {"countryCode": "IT", "name": "Italy"}
        ]
        """;

  public static final String COUNTRY_INFO_DE_JSON =
      """
        {
          "commonName": "Germany",
          "officialName": "Federal Republic of Germany",
          "countryCode": "DE",
          "region": "Europe"
        }
        """;

  public static final String NOT_FOUND_JSON =
      """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "The provided country code is invalid or not recognized."
        }
        """;

  private NagerdateResponseTestData() {}

  public static List<CountryV3Dto> availableCountries() {
    return List.of(
        new CountryV3Dto("AL", "Albania"),
        new CountryV3Dto("DE", "Germany"),
        new CountryV3Dto("IT", "Italy"));
  }
}
