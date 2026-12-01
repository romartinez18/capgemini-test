package com.capgemini.test.code.clients;

import com.capgemini.test.code.adapters.DniHttpAdapter;
import com.capgemini.test.code.adapters.NotificationHttpAdapter;
import com.capgemini.test.code.application.notifications.EmailNotificationChannel;
import com.capgemini.test.code.application.notifications.SmsNotificationChannel;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import org.springframework.test.web.client.MockRestServiceServer;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.springframework.web.client.RestClient;
import com.capgemini.test.code.domain.UserRole;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.junit.jupiter.api.Test;
import java.util.List;

class HttpAdaptersTest {
  @Test
  void dniAdapterSendsPatchAndAcceptsSuccessfulDni() {
    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    
        server.expect(requestTo("http://mock/check-dni"))
                        .andExpect(method(HttpMethod.PATCH))
                        .andExpect(content().json("{\"dni\":\"23454234W\"}"))
                        .andRespond(withSuccess());

    DniHttpAdapter adapter = new DniHttpAdapter(builder, "http://mock");

    assertTrue(adapter.isValid("23454234W"));
    server.verify();
  }

  @Test
  void dniAdapterTreatsConflictAsInvalidDni() {
    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://mock/check-dni"))
                        .andExpect(method(HttpMethod.PATCH))
                        .andRespond(withStatus(HttpStatus.CONFLICT));

    DniHttpAdapter adapter = new DniHttpAdapter(builder, "http://mock");

    assertFalse(adapter.isValid("99999999w"));
    server.verify();
  }

  @Test
  void notificationAdapterRoutesAdminToEmailAndSuperadminToSms() {
    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://mock/email"))
                        .andExpect(method(HttpMethod.POST))
                        .andExpect(content().json("{\"email\":\"admin@example.com\",\"message\":\"usuario guardado\"}"))
                        .andRespond(withSuccess());
        
        server.expect(requestTo("http://mock/sms"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(content().json("{\"phone\":\"600000001\",\"message\":\"usuario guardado\"}"))
            .andRespond(withSuccess());

    NotificationHttpAdapter adapter = new NotificationHttpAdapter(
                            List.of(
                                new EmailNotificationChannel(
                                                              builder, 
                                                              "http://mock"
                                                             ),
                                new SmsNotificationChannel(
                                                            builder, 
                                                            "http://mock"
                                                           )
                            )
                          );

    adapter.notify(UserRole.ADMIN, "admin@example.com", "600000001", "usuario guardado");
    adapter.notify(UserRole.SUPERADMIN, "root@example.com", "600000001", "usuario guardado");
    server.verify();
  }
}
