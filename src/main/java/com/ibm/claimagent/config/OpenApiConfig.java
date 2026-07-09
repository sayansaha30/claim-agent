package com.ibm.claimagent.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${app.public-url:}")
    private String publicUrl;

    @Bean
    public OpenAPI claimAgentOpenAPI() {
        List<Server> servers = new ArrayList<>();
        if (publicUrl != null && !publicUrl.isBlank()) {
            servers.add(new Server()
                    .url(publicUrl)
                    .description("Public server (ngrok / external)"));
        }
        servers.add(new Server()
                .url("http://localhost:" + serverPort)
                .description("Local development server"));

        return new OpenAPI()
                .info(new Info()
                        .title("Claim Agent Tool APIs")
                        .description("Spring Boot REST APIs backing the IBM watsonx Orchestrate Auto Claim Agent. " +
                                "Each endpoint is imported as a tool into the Orchestrate agent workflow.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("IBM Claim Agent")
                                .email("claimagent@ibm.com")))
                .servers(servers);
    }
}
