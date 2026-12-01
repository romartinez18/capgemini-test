package com.capgemini.test.code.services;

import com.capgemini.test.code.application.UserSavedEvent;
import com.capgemini.test.code.domain.Room;
import com.capgemini.test.code.domain.User;
import com.capgemini.test.code.domain.UserRole;
import com.capgemini.test.code.exceptions.RoomNotFoundException;
import com.capgemini.test.code.repositories.RoomRepository;
import com.capgemini.test.code.repositories.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserPersistenceService {
  private final UserRepository users;
  private final RoomRepository rooms;
  private final ApplicationEventPublisher events;
  
  public UserPersistenceService(
                                UserRepository users, 
                                RoomRepository rooms, 
                                ApplicationEventPublisher events
                               ) {
    this.users = users;
    this.rooms = rooms;
    this.events = events;
  }

  @Transactional
  public Long save(String name, String email, String phone, UserRole role, String dni, long roomId) {
    Room room = rooms.findById(roomId).orElseThrow(() -> new RoomNotFoundException(roomId));
    User saved = users.saveAndFlush(new User(name, email, dni, phone, role, room));
    
        events.publishEvent(new UserSavedEvent(role, email, phone));
        
    return saved.getId();
  }
}
