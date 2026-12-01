package com.capgemini.test.code.adapters;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import com.capgemini.test.code.clients.ExternalServices;
import java.util.Map;

@Component
public class DniHttpAdapter implements ExternalServices.DniValidator {
  private final RestClient client;

  public DniHttpAdapter(RestClient.Builder builder, @Value("${external.service.url}") String url) {
    this.client = builder.baseUrl(url).build();
  }

  @Override
  public boolean isValid(String dni) {
    try {
      client.patch().uri("/check-dni").body( Map.of("dni", dni) ).retrieve()
          .onStatus(HttpStatusCode::isError, (request, response) -> {
            throw new DniRejectedException(
                                            response.getStatusCode().value()
                                           );
          }).toBodilessEntity();
      return true;
    } catch (DniRejectedException rejected) {
      if (rejected.status == 409) return false;
        throw rejected;
    } catch (RestClientResponseException ex) {
      if (ex.getStatusCode().value() == 409) return false;
        throw ex;
    }
  }

  private static class DniRejectedException extends RuntimeException {
    private final int status;
    private DniRejectedException(int status) { this.status = status; }
  }
}
