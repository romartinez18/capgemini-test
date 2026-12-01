package com.capgemini.test.code.application.notifications;

import com.capgemini.test.code.adapters.NotificationChannel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.capgemini.test.code.domain.UserRole;
import java.util.Map;

@Component
public class SmsNotificationChannel implements NotificationChannel {
  private final RestClient client;

  public SmsNotificationChannel(
                                RestClient.Builder builder,
                                @Value("${external.service.url}") String url
                               ) {
    this.client = builder.baseUrl(url).build();
  }

  @Override
  public UserRole role() {
    return UserRole.SUPERADMIN;
  }

  @Override
  public void send(String email, String phone, String message) {
        client.post().uri("/sms")
                    .body(Map.of("phone", phone, "message", message))
                    .retrieve().toBodilessEntity();
  }
}