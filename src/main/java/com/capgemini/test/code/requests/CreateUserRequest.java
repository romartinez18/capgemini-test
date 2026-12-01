package com.capgemini.test.code.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public record CreateUserRequest(
        @Schema(
                description = "Nombre de hasta 6 caracteres.", 
                example = "pablo", maxLength = 6
               )
        @NotBlank @Size(max = 6) String name,
        @Schema(description = "Email del usuario.", example = "email@email.com")
        @NotBlank @Pattern(
                            regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", 
                            message = "email"
                          ) String email,
        @Schema(description = "Teléfono del usuario.", example = "677998899")
        @NotBlank String phone,
        @Schema(
                description = "Rol que determina el canal de notificación.", 
                allowableValues = {"admin", "superadmin"}, example = "admin"
               )
        @JsonProperty("rol") @NotBlank String rol,
        @Schema(description = "DNI validado por el mock server.", example = "23454234W")
        @NotBlank String dni
    ) {
}
