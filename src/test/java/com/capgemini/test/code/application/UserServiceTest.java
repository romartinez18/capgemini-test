package com.capgemini.test.code.application;

import com.capgemini.test.code.clients.ExternalServices;
import com.capgemini.test.code.exceptions.UserConflictException;
import com.capgemini.test.code.exceptions.UserNotFoundException;
import com.capgemini.test.code.repositories.UserRepository;
import com.capgemini.test.code.services.UserPersistenceService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.capgemini.test.code.services.UserService;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import com.capgemini.test.code.domain.UserRole;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
  @Mock UserRepository users;
  @Mock ExternalServices.DniValidator dniValidator;
  @Mock UserPersistenceService persistence;
  @Mock com.capgemini.test.code.domain.User savedUser;

  private UserService service;

  @BeforeEach
  void setUp() {
    service = new UserService(users, dniValidator, persistence);
  }

  @Test
  void createsUserAndPublishesEventAfterSuccessfulValidation() {
    when(users.existsByEmailIgnoreCase("admin@example.com")).thenReturn(false);
    when(dniValidator.isValid("23454234W")).thenReturn(true);
    when(persistence.save("pablo", "admin@example.com", "677998899", UserRole.ADMIN,
        "23454234W", 1L)).thenReturn(41L);

    Long id = service.create("pablo", " Admin@Example.com ", "677998899", "admin", "23454234W", 1L);

    assertEquals(41L, id);
    verify(persistence).save("pablo", "admin@example.com", "677998899", UserRole.ADMIN,
        "23454234W", 1L);
  }

  @Test
  void rejectsExistingEmailBeforeCallingExternalDniService() {
    when(users.existsByEmailIgnoreCase("admin@example.com")).thenReturn(true);

    UserConflictException exception = assertThrows(UserConflictException.class,
        () -> service.create("pablo", "admin@example.com", "677998899", "admin", "23454234W", 1L));

    assertEquals("email", exception.getField());
    verify(dniValidator, never()).isValid(any());
    verify(persistence, never()).save("pablo", "admin@example.com", "677998899", UserRole.ADMIN,
        "23454234W", 1L);
  }

  @Test
  void rejectsDniWhenExternalValidatorReturnsFalse() {
    when(users.existsByEmailIgnoreCase("admin@example.com")).thenReturn(false);
    when(dniValidator.isValid("99999999w")).thenReturn(false);

    UserConflictException exception = assertThrows(UserConflictException.class,
        () -> service.create("pablo", "admin@example.com", "677998899", "admin", "99999999w", 1L));

    assertEquals("dni", exception.getField());
    verify(persistence, never()).save("pablo", "admin@example.com", "677998899", UserRole.ADMIN,
        "99999999w", 1L);
  }

  @Test
  void rejectsUnsupportedRoleBeforeDatabaseOrExternalCalls() {
    UserConflictException exception = assertThrows(UserConflictException.class,
        () -> service.create("pablo", "admin@example.com", "677998899", "user", "23454234W", 1L));

    assertEquals("rol", exception.getField());
    verifyNoExternalOrDatabaseCall();
  }

  @Test
  void getReturnsUserWithinRequestedRoom() {
    when(users.findByIdAndRoomId(41L, 1L)).thenReturn(Optional.of(savedUser));

    org.junit.jupiter.api.Assertions.assertSame(savedUser, service.get(41L, 1L));
  }

  @Test
  void getRejectsUserOutsideRequestedRoom() {
    when(users.findByIdAndRoomId(41L, 1L)).thenReturn(Optional.empty());

    assertThrows(UserNotFoundException.class, () -> service.get(41L, 1L));
  }

  private void verifyNoExternalOrDatabaseCall() {
    verify(users, never()).existsByEmailIgnoreCase("admin@example.com");
    verify(dniValidator, never()).isValid("23454234W");
    verify(persistence, never()).save("pablo", "admin@example.com", "677998899", UserRole.ADMIN,
        "23454234W", 1L);
  }
}
