package com.capgemini.test.code.web;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfiguration {
  private static final Server APPLICATION_SERVER = new Server()
                                                        .url("http://localhost:8080")
                                                        .description("Aplicación Spring Boot");
  private static final Server MOCK_SERVER = new Server()
                                                    .url("http://localhost:1080")
                                                    .description("Mock server externo");

  @Bean
  OpenAPI usersApi() {
    return new OpenAPI()
        .info(new Info()
        .title("Capgemini Users API")
        .version("1.0.0")
        .description("API de gestión de usuarios y contratos de los servicios mock externos."))
        .servers(
                  List.of(APPLICATION_SERVER)
                )
        .tags(
              List.of(
                      new Tag().name("Mock server")
                                .description("Servicios externos simulados")
                     )
             )
        .paths(mockServerPaths());
  }

  private Paths mockServerPaths() {
    ObjectSchema dniSchema = new ObjectSchema();
        dniSchema.addProperties("dni", new StringSchema()
                                            .description("DNI que se desea validar.")
                                );

    ObjectSchema emailSchema = new ObjectSchema();
        emailSchema.addProperty("email", new StringSchema().description("Email de destino."));
        emailSchema.addProperty("message", new StringSchema().description("Contenido de la notificación."));

    ObjectSchema smsSchema = new ObjectSchema();
        smsSchema.addProperty("phone", new StringSchema().description("Teléfono de destino."));
        smsSchema.addProperty("message", new StringSchema().description("Contenido de la notificación."));

    Paths paths = new Paths();
    
        paths.addPathItem("/check-dni", new PathItem().patch(mockOperation(
            "Validar DNI", "Devuelve 200 para cualquier DNI salvo 99999999w, que devuelve 409.",
            dniSchema, Map.of("dni", "23454234W"), "200", "DNI válido", "409", "DNI inválido")));
        
        paths.addPathItem("/email", new PathItem().post(mockOperation(
            "Enviar notificación por email", "El mock responde 200.", emailSchema,
            Map.of("email", "email@email.com", "message", "usuario guardado"),
            "200", "Notificación aceptada", null, null)));
        paths.addPathItem("/sms", new PathItem().post(mockOperation(
            "Enviar notificación por SMS", "El mock responde 200.", smsSchema,
            Map.of("phone", "677998899", "message", "usuario guardado"),
            "200", "Notificación aceptada", null, null)));
        
    return paths;
  }

  private Operation mockOperation(
                                  String summary, String description, 
                                  ObjectSchema schema,
                                  Map<String, String> example, 
                                  String successCode, String successDescription,
                                  String errorCode, String errorDescription
                                 ) {
    ApiResponse responseDescription = new ApiResponse();

    ApiResponses responses = new ApiResponses()
                                    .addApiResponse(
                                                     successCode,
                                                     responseDescription.description(successDescription)
                                                     );
    
      if (errorCode != null) {
        responses.addApiResponse(
                                 errorCode, 
                                 responseDescription.description(errorDescription)
                                );
      }
        
    return new Operation()
                    .tags(List.of("Mock server"))
                    .summary(summary)
                    .description(description)
                    .servers(List.of(MOCK_SERVER))
                    .requestBody(new RequestBody()
                        .required(true)
                        .content(new Content().addMediaType("application/json",
                            new MediaType().schema(schema).example(example))))
                    .responses(responses);
  }
}
