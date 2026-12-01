package com.capgemini.test.code.responses;

import com.capgemini.test.code.domain.User;

public record UserResponse(Long id, String name, String email, String phone, String rol, String dni) {
  public static UserResponse from(User user) {
    return new UserResponse(
                            user.getId(), user.getName(), user.getEmail(), 
                            user.getPhone(), user.getRole().name().toLowerCase(), 
                            user.getDni()
                           );
  }
}
