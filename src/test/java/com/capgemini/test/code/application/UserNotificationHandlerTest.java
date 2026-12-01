package com.capgemini.test.code.application;

import com.capgemini.test.code.clients.ExternalServices;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.capgemini.test.code.domain.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserNotificationHandlerTest {
  @Mock ExternalServices.Notifier notifier;
  @InjectMocks UserNotificationHandler handler;

  @Test
  void sendsTheSavedMessageForTheUserRole() {
    handler.onUserSaved(
                        new UserSavedEvent(
                                            UserRole.SUPERADMIN, 
                                            "root@example.com", 
                                            "600000001"
                                          )
                       );

    verify(notifier).notify(
                            UserRole.SUPERADMIN, 
                            "root@example.com", 
                            "600000001", 
                            "usuario guardado"
                           );
    verifyNoMoreInteractions(notifier);
  }

  @Test
  void notificationFailureDoesNotEscapeTheAfterCommitHandler() {
    doThrow(
            new IllegalStateException("mock unavailable")
           ).when(notifier).notify(
                                    UserRole.ADMIN, 
                                    "admin@example.com", 
                                    "600000001", 
                                    "usuario guardado"
                                  );

    handler.onUserSaved(
                        new UserSavedEvent(
                                            UserRole.ADMIN,
                                            "admin@example.com", 
                                            "600000001"
                                           )
                       );
  }
}
