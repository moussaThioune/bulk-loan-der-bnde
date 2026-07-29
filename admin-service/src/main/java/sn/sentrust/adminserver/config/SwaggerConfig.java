package sn.sentrust.adminserver.config;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BulkLoan - Amplitude API")
                        .description(
                                "API de gestion des prets et comptes via Amplitude.\n\n" +
                                        "**Comment s'authentifier :**\n" +
                                        "1. Recuperer un token via Postman\n" +
                                        "2. Copier la valeur de **access_token**\n" +
                                        "3. Cliquer sur **Authorize** et coller le token"
                        )
                        .version("V1.0")
                        .contact(new Contact().name("STT BulkLoan Team")))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Coller votre access_token ici (sans le prefixe Bearer)")
                        )
                )
                .addSecurityItem(new SecurityRequirement()
                        .addList(SECURITY_SCHEME_NAME));
    }
}