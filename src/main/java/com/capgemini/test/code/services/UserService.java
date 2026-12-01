package com.capgemini.test.code.services;

import com.capgemini.test.code.clients.ExternalServices;
import com.capgemini.test.code.domain.User;
import com.capgemini.test.code.domain.UserRole;
import com.capgemini.test.code.exceptions.UserConflictException;
import com.capgemini.test.code.exceptions.UserNotFoundException;
import com.capgemini.test.code.repositories.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UserService {
  private final UserRepository users;
  private final ExternalServices.DniValidator dniValidator;
  private final UserPersistenceService persistence;
  
  public UserService(
                    UserRepository users, 
                    ExternalServices.DniValidator dniValidator,
                    UserPersistenceService persistence
                  ) {
    this.users = users;
    this.dniValidator = dniValidator;
    this.persistence = persistence;
  }

  public Long create(String name, String email, String phone, String roleValue, String dni, long roomId) {
    UserRole role;
    
     try {
       role = UserRole.from(roleValue);
     } catch (IllegalArgumentException exception) {
       throw new UserConflictException("rol");
     }
    
     email = email.trim().toLowerCase(java.util.Locale.ROOT);
    
      if (users.existsByEmailIgnoreCase(email)) throw new UserConflictException("email");
      if (!dniValidator.isValid(dni)) throw new UserConflictException("dni");
    
    return persistence.save(name, email, phone, role, dni, roomId);
  }

  @Transactional(readOnly = true)
  public User get(long id, long roomId) {
    return users.findByIdAndRoomId(id, roomId).orElseThrow(() -> new UserNotFoundException(id));
  }
}
