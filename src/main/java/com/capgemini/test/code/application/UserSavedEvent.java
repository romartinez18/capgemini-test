package com.capgemini.test.code.application;

import com.capgemini.test.code.domain.UserRole;

public record UserSavedEvent(UserRole role, String email, String phone) {
}
