package com.capgemini.test.code.domain;

import com.capgemini.test.code.domain.UserRole;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class UserRoleTest {
  @Test
  void parsesAllowedRolesWithoutCaseSensitivity() {
    assertEquals(UserRole.ADMIN, UserRole.from("admin"));
    assertEquals(UserRole.SUPERADMIN, UserRole.from("SuPeRaDmIn"));
  }

  @Test
  void rejectsOtherRoles() {
    assertThrows(IllegalArgumentException.class, () -> UserRole.from("user"));
  }
}
