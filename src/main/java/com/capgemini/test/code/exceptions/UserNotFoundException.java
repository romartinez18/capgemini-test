package com.capgemini.test.code.exceptions;

public class UserNotFoundException extends RuntimeException {
  public UserNotFoundException(long id) { 
    super("User " + id + " not found"); 
  }
}
