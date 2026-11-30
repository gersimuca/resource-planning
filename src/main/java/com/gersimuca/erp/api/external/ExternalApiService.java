package com.gersimuca.erp.api.external;

import com.gersimuca.erp.common.exception.ExternalApiError;
import com.gersimuca.erp.common.exception.ExternalApiException;
import feign.FeignException;
import feign.codec.DecodeException;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/**
 * Generic service to execute any external API call.
 *
 * @param <C> API client type
 */
@RequiredArgsConstructor
public class ExternalApiService<C> {

  protected final C apiClient;

  /**
   * Execute an API call and unwrap the ResponseEntity body.
   *
   * @param apiCall Supplier of the ResponseEntity
   * @param <R> Response type
   * @return response body
   */
  protected <R> ResponseEntity<R> execute(Supplier<ResponseEntity<R>> apiCall) {

    final ResponseEntity<R> response;

    try {
      response = apiCall.get();
    } catch (FeignException ex) {
      throw translateFeignException(ex);
    } catch (RuntimeException ex) {
      throw new ExternalApiException(ExternalApiError.UNEXPECTED_FAILURE, ex);
    }

    validateResponse(response);

    return response;
  }

  private ExternalApiException translateFeignException(final FeignException ex) {
    if (ex instanceof DecodeException) {
      return new ExternalApiException(ExternalApiError.RESPONSE_DECODE_FAILED, ex);
    }

    if (ex.status() >= 0) {
      return new ExternalApiException(ExternalApiError.HTTP_REQUEST_FAILED, ex, ex.status());
    }

    return new ExternalApiException(ExternalApiError.COMMUNICATION_FAILED, ex);
  }

  private void validateResponse(final ResponseEntity<?> response) {
    if (response == null) {
      throw new ExternalApiException(ExternalApiError.EMPTY_RESPONSE, null);
    }

    if (!response.getStatusCode().is2xxSuccessful()) {
      throw new ExternalApiException(
          ExternalApiError.INVALID_STATUS, null, response.getStatusCode());
    }

    MediaType contentType = response.getHeaders().getContentType();

    if (contentType == null || !contentType.includes(MediaType.APPLICATION_JSON)) {
      throw new ExternalApiException(ExternalApiError.INVALID_CONTENT_TYPE, null, contentType);
    }
  }
}
