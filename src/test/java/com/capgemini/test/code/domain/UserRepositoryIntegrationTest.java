package com.capgemini.test.code.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.capgemini.test.code.repositories.RoomRepository;
import com.capgemini.test.code.repositories.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Optional;
import java.util.UUID;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryIntegrationTest {
  private static final String EMAIL = "repository-" + UUID.randomUUID().toString().substring(0, 8) + "@example.test";
  @Autowired UserRepository users;
  @Autowired RoomRepository rooms;

  @Test
  void persistsUserAndFindsItOnlyInItsRoom() {
    Room room = rooms.findById(1L).orElseThrow();
    User saved = users.saveAndFlush(
                                    new User(
                                             "pablo", EMAIL, "23454234W",
                                             "677998899", UserRole.ADMIN, room
                                            )
                                   );

    Optional<User> found = users.findByIdAndRoomId(saved.getId(), 1L);

    assertTrue(found.isPresent());
    assertEquals(EMAIL, found.orElseThrow().getEmail());
    assertTrue(users.existsByEmailIgnoreCase(EMAIL.toUpperCase()));
    assertFalse(users.findByIdAndRoomId(saved.getId(), 2L).isPresent());
  }

  @Test
  void databaseRejectsDuplicateEmail() {
    Room room = rooms.findById(1L).orElseThrow();
    users.saveAndFlush(
                        new User(
                                 "pablo", EMAIL, "23454234W",
                                 "677998899", UserRole.ADMIN, room
                                 )
                       );

    assertThrows(
                 DataIntegrityViolationException.class,
                 () -> users.saveAndFlush(
                                           new User(
                                                    "lucia", EMAIL, "23454235W",
                                                    "677998898", UserRole.SUPERADMIN, 
                                                    room
                                                    )
                                         )
                );
  }
}
