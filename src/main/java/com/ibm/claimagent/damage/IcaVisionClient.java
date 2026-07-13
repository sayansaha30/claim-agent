package com.ibm.claimagent.damage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Calls the IBM ICA OpenAI-compatible vision API to perform real AI-powered
 * vehicle damage assessment from a Cloudinary image URL.
 *
 * <p>Sends a structured prompt + image URL to {@code /chat/completions} and
 * instructs the model to respond with strict JSON matching our
 * {@link com.ibm.claimagent.damage.dto.DamageAssessResponse} fields.
 *
 * <p>Returns {@code null} on any failure (network, timeout, JSON parse error)
 * so the caller can silently fall back to the mock assessment.
 *
 * <p>To switch models, change {@code ica.model} in {@code application.properties}
 * — no code change needed.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IcaVisionClient {

    private static final String CHAT_PATH = "/chat/completions";

    /**
     * Internal record representing the structured JSON the model is asked to return.
     * {@code @JsonIgnoreProperties(ignoreUnknown = true)} tolerates any extra fields
     * the model may include.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record IcaDamageResult(
            String severity,
            List<String> affectedParts,
            boolean repairFeasible,
            double estimatedRepairCost,
            String assessmentNotes,
            double confidence
    ) {}

    private final IcaProperties icaProperties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Analyses the vehicle damage image at {@code imageUrl} using the configured
     * ICA vision model and returns a structured {@link IcaDamageResult}.
     *
     * @param imageUrl    public HTTPS URL of the damage image (Cloudinary URL)
     * @param vehicleType vehicle type string (e.g. SEDAN) — included in prompt context
     * @param damageType  reported damage type (e.g. FRONT_COLLISION) — included in prompt context
     * @return parsed assessment result, or {@code null} if the ICA call fails for any reason
     */
    public IcaDamageResult analyzeImage(String imageUrl, String vehicleType, String damageType) {
        if (!StringUtils.hasText(imageUrl)) {
            log.debug("IcaVisionClient: imageUrl is blank — skipping ICA call");
            return null;
        }

        try {
            log.debug("IcaVisionClient: calling model={} with imageUrl={}", icaProperties.getModel(), imageUrl);

            Map<String, Object> requestBody = buildRequestBody(imageUrl, vehicleType, damageType);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(icaProperties.getApiKey());

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            String url = icaProperties.getBaseUrl() + CHAT_PATH;

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(url, entity, Map.class);

            String content = extractContent(response);
            log.debug("IcaVisionClient: raw model response content: {}", content);

            IcaDamageResult result = parseResult(content);
            log.debug("IcaVisionClient: parsed result: severity={}, parts={}, cost={}",
                    result.severity(), result.affectedParts(), result.estimatedRepairCost());
            return result;

        } catch (Exception e) {
            log.warn("IcaVisionClient: ICA call failed — falling back to mock. Reason: {}", e.getMessage());
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Builds the OpenAI-compatible /chat/completions request body.
     *
     * <p>Message structure:
     * <ul>
     *   <li>system — expert vehicle damage assessor context</li>
     *   <li>user — multipart content: text instruction + image_url part</li>
     * </ul>
     *
     * <p>The prompt instructs the model to respond ONLY with strict JSON —
     * no markdown, no explanation — so Jackson can parse it directly.
     */
    private Map<String, Object> buildRequestBody(String imageUrl, String vehicleType, String damageType) {
        String systemPrompt =
                "You are an expert vehicle damage assessor working for an auto insurance company. " +
                "Your job is to analyse vehicle damage images and produce structured assessments. " +
                "You MUST respond ONLY with valid JSON — no markdown code fences, no explanation text, no preamble. " +
                "Your entire response must be a single parseable JSON object.";

        String vehicle = StringUtils.hasText(vehicleType) ? vehicleType : "UNKNOWN";
        String damage  = StringUtils.hasText(damageType)  ? damageType  : "UNKNOWN";

        String userText =
                "Analyse the vehicle damage visible in this image.\n" +
                "Vehicle type: " + vehicle + "\n" +
                "Reported damage category: " + damage + "\n\n" +
                "Respond ONLY with this exact JSON structure — no other text:\n" +
                "{\n" +
                "  \"severity\": \"<MINOR|MODERATE|SEVERE|TOTAL_LOSS>\",\n" +
                "  \"affectedParts\": [\"<PART_1>\", \"<PART_2>\"],\n" +
                "  \"repairFeasible\": <true|false>,\n" +
                "  \"estimatedRepairCost\": <number in USD>,\n" +
                "  \"assessmentNotes\": \"<detailed observations about visible damage>\",\n" +
                "  \"confidence\": <0.0 to 1.0>\n" +
                "}\n\n" +
                "Guidelines:\n" +
                "- severity: MINOR = cosmetic only, MODERATE = functional damage, SEVERE = structural, TOTAL_LOSS = beyond economical repair\n" +
                "- affectedParts: use uppercase part names e.g. FRONT_BUMPER, HOOD, RADIATOR, WINDSHIELD, ENGINE, FRAME\n" +
                "- estimatedRepairCost: realistic USD estimate based on visible damage\n" +
                "- confidence: your confidence in this assessment from 0.0 to 1.0";

        // Multipart user content: text instruction + image_url
        List<Map<String, Object>> userContent = List.of(
                Map.of("type", "text", "text", userText),
                Map.of("type", "image_url", "image_url", Map.of("url", imageUrl))
        );

        List<Map<String, Object>> messages = List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user",   "content", userContent)
        );

        return Map.of(
                "model",    icaProperties.getModel(),
                "messages", messages
        );
    }

    /**
     * Extracts the text content from {@code choices[0].message.content} in the
     * standard OpenAI-compatible response envelope.
     */
    @SuppressWarnings("unchecked")
    private String extractContent(Map<String, Object> response) {
        if (response == null) {
            throw new RuntimeException("ICA returned null response");
        }
        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new RuntimeException("ICA response has no choices: " + response);
        }
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        if (message == null) {
            throw new RuntimeException("ICA response choice has no message");
        }
        String content = (String) message.get("content");
        if (!StringUtils.hasText(content)) {
            throw new RuntimeException("ICA response message content is blank");
        }
        return content;
    }

    /**
     * Strips markdown code fences (```json ... ```) if the model wrapped its output,
     * then parses the JSON into an {@link IcaDamageResult}.
     */
    private IcaDamageResult parseResult(String content) throws Exception {
        String json = content.trim();

        // Strip ```json ... ``` or ``` ... ``` fences if present
        if (json.startsWith("```")) {
            int firstNewline = json.indexOf('\n');
            int lastFence    = json.lastIndexOf("```");
            if (firstNewline > 0 && lastFence > firstNewline) {
                json = json.substring(firstNewline + 1, lastFence).trim();
            }
        }

        return objectMapper.readValue(json, IcaDamageResult.class);
    }
}
