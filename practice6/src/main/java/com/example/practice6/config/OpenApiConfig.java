
package com.example.practice6.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI practice6OpenAPI() {

        return new OpenAPI()
                .info(
                        new Info()
                                .title("Practice 6 API")
                                .version("1.0.0")
                                .description(
                                        """
                                        Documented REST API with
                                        a resilient outbound client,
                                        configured timeouts and fallback.
                                        """
                                )
                );
    }
}
