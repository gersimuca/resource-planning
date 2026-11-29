package com.gersimuca.erp.common.exception;

public class ExternalApiException extends RuntimeException {

  public ExternalApiException(ExternalApiError error, Throwable cause, Object... args) {
    super(error.format(args), cause);
  }
}
