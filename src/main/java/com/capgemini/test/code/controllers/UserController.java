package com.capgemini.test.code.controllers;

import com.capgemini.test.code.exceptions.ApiErrorResponse;
import com.capgemini.test.code.requests.CreateUserRequest;
import com.capgemini.test.code.responses.CreateUserResponse;
import com.capgemini.test.code.responses.UserResponse;
import com.capgemini.test.code.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
  @Operation(summary = "Registrar un usuario", description = "Valida los datos y registra el usuario en la sala 1.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Usuario creado; devuelve su id",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = CreateUserResponse.class))),
      @ApiResponse(responseCode = "409", description = "Los datos no cumplen las reglas de negocio",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = ApiErrorResponse.class),
              examples = @ExampleObject(value = "{\"code\":409,\"message\":\"error validation dni\"}"))),
      @ApiResponse(responseCode = "429", description = "Se alcanzó el límite de peticiones",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = ApiErrorResponse.class),
              examples = @ExampleObject(value = "{\"code\":429,\"message\":\"rate limit exceeded\"}")))
  })
  public ResponseEntity<CreateUserResponse> create(@Valid @RequestBody CreateUserRequest request) {
    Long id = service.create(request.name(), request.email(), request.phone(), request.rol(), request.dni(), 1L);
    
    return ResponseEntity.created(URI.create("/rooms/1/users/" + id)).body(new CreateUserResponse(id));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Consultar un usuario", description = "Devuelve un usuario perteneciente a la sala 1.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
      @ApiResponse(responseCode = "404", description = "Usuario no encontrado en la sala"),
      @ApiResponse(responseCode = "429", description = "Se alcanzó el límite de peticiones",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = ApiErrorResponse.class),
              examples = @ExampleObject(value = "{\"code\":429,\"message\":\"rate limit exceeded\"}")))
  })
  public UserResponse get(@PathVariable("id") long id) {
    return UserResponse.from(service.get(id, 1L));
  }
}
