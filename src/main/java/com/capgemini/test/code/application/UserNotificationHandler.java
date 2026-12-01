package com.capgemini.test.code.application;

import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import com.capgemini.test.code.clients.ExternalServices;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

@Component
public class UserNotificationHandler {
  private static final Logger log = LoggerFactory.getLogger(UserNotificationHandler.class);
  private final ExternalServices.Notifier notifier;

  public UserNotificationHandler(ExternalServices.Notifier notifier) { 
    this.notifier = notifier;
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  @Async("notificationExecutor")
  public void onUserSaved(UserSavedEvent event) {
    try {
      notifier.notify(event.role(), event.email(), event.phone(), "usuario guardado");
    } catch (RuntimeException exception) {
      log.error("User was saved, but the notification could not be delivered", exception);
    }
  }
}
