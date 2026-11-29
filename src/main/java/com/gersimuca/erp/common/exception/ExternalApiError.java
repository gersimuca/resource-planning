package com.gersimuca.erp.common.exception;

public enum ExternalApiError {
  RESPONSE_DECODE_FAILED(
      "External API returned a response that could not be decoded as the expected JSON payload."),
  HTTP_REQUEST_FAILED("External API request failed with HTTP status %d."),
  COMMUNICATION_FAILED(
      "Could not communicate with the external API; no HTTP response was received."),
  UNEXPECTED_FAILURE("Unexpected failure while invoking the external API."),
  EMPTY_RESPONSE("External API call returned no response."),
  INVALID_STATUS("External API returned an unsuccessful HTTP status: %s."),
  INVALID_CONTENT_TYPE("External API returned Content-Type '%s'; expected 'application/json'.");

  private final String message;

  ExternalApiError(String message) {
    this.message = message;
  }

  public String format(Object... args) {
    return args.length == 0 ? message : message.formatted(args);
  }
}
