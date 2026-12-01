package com.capgemini.test.code.exceptions;

public class RoomNotFoundException extends RuntimeException {
  public RoomNotFoundException(long id) { 
    super("Room " + id + " not found"); 
  }
}
