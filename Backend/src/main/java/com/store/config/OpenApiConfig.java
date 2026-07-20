package com.store.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Mohammad Ali Store API")
                        .version("1.0.0")
                        .description("E-commerce platform REST API with multi-role authentication")
                        .contact(new Contact()
                                .name("Mohammad Ali Store")
                                .email("support@mohammadalistore.com"))
                        .license(new License()
                                .name("Proprietary")
                                .url("https://mohammadalistore.com/license")));
    }
}
