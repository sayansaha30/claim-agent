package com.ibm.claimagent.damage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for the IBM ICA OpenAI-compatible vision API.
 *
 * <p>To switch models (e.g. from claude-sonnet-5 to gpt-4o), change
 * {@code ica.model} in {@code application.properties} — no code change needed.
 */
@Data
@Component
@ConfigurationProperties(prefix = "ica")
public class IcaProperties {

    /** ICA API key (Bearer token) */
    private String apiKey;

    /** Base URL of the ICA OpenAI-compatible endpoint */
    private String baseUrl;

    /** Model to use for vision-based damage assessment (e.g. claude-sonnet-5, gpt-4o) */
    private String model;
}
