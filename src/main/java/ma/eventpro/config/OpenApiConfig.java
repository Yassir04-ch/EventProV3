package ma.eventpro.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenApi(){
        return new OpenAPI()
                .components(new Components()
                .addSecuritySchemes("basicAuth",new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("basic")
                )
                )
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}
