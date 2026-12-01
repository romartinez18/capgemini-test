package com.capgemini.test.code.exceptions;

public class UserConflictException extends RuntimeException {
  private final String field;
  
  public UserConflictException(String field) { 
    super(field); 
    this.field = field; 
  }
  public String getField() { 
    return field; 
  }
}
