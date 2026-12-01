package com.capgemini.test.code.domain;

import java.util.Locale;

public enum UserRole {
  ADMIN, SUPERADMIN;

  public static UserRole from(String value) {
    if (value == null) throw new IllegalArgumentException("rol");
    try {
      return UserRole.valueOf(value.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException exception) {
      throw new IllegalArgumentException("rol", exception);
    }
  }
}
