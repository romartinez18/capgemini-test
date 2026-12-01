package com.capgemini.test.code.responses;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Identificador generado para el usuario creado.")
public record CreateUserResponse(
                                 @Schema(
                                         description = "ID incremental del usuario.", 
                                         example = "1"
                                        ) Long id) {
}