package com.ibm.claimagent.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    /**
     * Shared RestTemplate bean used by ImageUploadService to POST
     * multipart uploads to Cloudinary.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
