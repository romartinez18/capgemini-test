package com.capgemini.test.code.clients;

import com.capgemini.test.code.domain.UserRole;

public final class ExternalServices {
  private ExternalServices() { }  
  
  public interface DniValidator { 
    boolean isValid(String dni); 
  }
  
  public interface Notifier {
    void notify(UserRole role, String email, String phone, String message);
  }
}
