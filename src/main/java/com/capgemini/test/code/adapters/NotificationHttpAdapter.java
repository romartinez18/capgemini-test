package com.capgemini.test.code.adapters;

import com.capgemini.test.code.clients.ExternalServices;
import com.capgemini.test.code.domain.UserRole;
import org.springframework.stereotype.Component;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;

/** Dispatches notifications to a role-specific strategy registered as a Spring bean. */
/**
 * Envia notificaciones para un rol especifico, implementando el patron strategy
 * registrado como un bean de Spring
 */
@Component
public class NotificationHttpAdapter implements ExternalServices.Notifier {
  private final Map<UserRole, NotificationChannel> channels;

  public NotificationHttpAdapter(List<NotificationChannel> channels) {
    this.channels = channels.stream()
                            .collect(Collectors
                                        .toUnmodifiableMap(
                                                        NotificationChannel::role, 
                                                        Function.identity()
                                                          )
                                     );
  }

  @Override
  public void notify(UserRole role, String email, String phone, String message) {
    NotificationChannel channel = channels.get(role);
    
        if (channel == null) {
          throw new IllegalArgumentException("No notification channel registered for role: " + role);
        }

    channel.send(email, phone, message);
  }
}
