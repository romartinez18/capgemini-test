package com.capgemini.test.code.controllers;

import com.capgemini.test.code.requests.CreateUserRequest;
import com.capgemini.test.code.responses.CreateUserResponse;
import com.capgemini.test.code.responses.UserResponse;
import com.capgemini.test.code.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;

@RestController
@RequestMapping("/rooms/1/users")
@Tag(name = "Users", description = "Registro y consulta de usuarios de la sala 1")
public class UserController {
  private final UserService service;
  public UserController(UserService service) { this.service = service; }

  @PostMapping
  public ResponseEntity<CreateUserResponse> create(@Valid @RequestBody CreateUserRequest request) {
    Long id = service.create(request.name(), request.email(), request.phone(), request.rol(), request.dni(), 1L);
    
    return ResponseEntity.created(URI.create("/rooms/1/users/" + id)).body(new CreateUserResponse(id));
  }

  @GetMapping("/{id}")
  public UserResponse get(@PathVariable("id") long id) {
    return UserResponse.from(service.get(id, 1L));
  }
}
