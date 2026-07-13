package com.ibm.claimagent.damage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

/**
 * Handles uploading a local image file to Cloudinary and returning a permanent public HTTPS URL.
 *
 * <p>Accepts either:
 * <ul>
 *   <li>A local file path (e.g. {@code C:\images\car.jpg} or {@code /home/user/car.jpg})
 *       — file is read from disk and uploaded to Cloudinary via signed upload API.</li>
 *   <li>An already-public HTTPS/HTTP URL — returned unchanged (pass-through).</li>
 * </ul>
 *
 * <p>Future: this same service can be extended to support IBM Cloud COS or S3 upload providers
 * without any change to callers — just swap the upload implementation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImageUploadService {

    private static final String UPLOAD_URL_TEMPLATE =
            "https://api.cloudinary.com/v1_1/%s/image/upload";

    private final CloudinaryProperties cloudinaryProperties;
    private final RestTemplate restTemplate;

    /**
     * Resolves the given {@code imageUrl} to a guaranteed-public HTTPS URL.
     *
     * <ul>
     *   <li>If {@code imageUrl} is null or blank → returns {@code null}.</li>
     *   <li>If {@code imageUrl} is a local file path → uploads to Cloudinary, returns public URL.</li>
     *   <li>If {@code imageUrl} is already an HTTP/HTTPS URL → returns it unchanged.</li>
     * </ul>
     *
     * @param imageUrl local file path or existing public URL
     * @return public HTTPS URL, or {@code null} if input was blank
     */
    public String uploadIfLocal(String imageUrl) {
        if (!StringUtils.hasText(imageUrl)) {
            log.debug("imageUrl is blank — skipping upload");
            return null;
        }

        if (isLocalPath(imageUrl)) {
            log.debug("Detected local file path: {} — uploading to Cloudinary", imageUrl);
            String publicUrl = uploadToCloudinary(imageUrl);
            log.debug("Cloudinary upload complete. Public URL: {}", publicUrl);
            return publicUrl;
        }

        log.debug("imageUrl is already a public URL — passing through: {}", imageUrl);
        return imageUrl;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Returns true if the string looks like a local filesystem path.
     * Handles Windows absolute (C:\ or C:/), Unix absolute (/), relative (./ or ~/).
     */
    private boolean isLocalPath(String url) {
        if (!StringUtils.hasText(url)) return false;
        // Already an HTTP/HTTPS URL → not local
        String lower = url.toLowerCase();
        if (lower.startsWith("http://") || lower.startsWith("https://")) return false;
        // Windows absolute: starts with a drive letter followed by :\ or :/
        if (url.length() >= 3 && Character.isLetter(url.charAt(0))
                && url.charAt(1) == ':' && (url.charAt(2) == '\\' || url.charAt(2) == '/')) {
            return true;
        }
        // Unix absolute or relative
        return url.startsWith("/") || url.startsWith("./") || url.startsWith("~");
    }

    /**
     * Uploads the file at {@code localFilePath} to Cloudinary using the signed upload API.
     *
     * <p>Signed upload flow:
     * <ol>
     *   <li>Compute {@code timestamp} = current Unix epoch seconds.</li>
     *   <li>Build the string-to-sign: {@code "timestamp=<ts>"}</li>
     *   <li>Append the API secret and SHA-1 hash the whole thing → hex {@code signature}.</li>
     *   <li>POST multipart body: {@code file}, {@code api_key}, {@code timestamp}, {@code signature}.</li>
     *   <li>Parse {@code secure_url} from the JSON response.</li>
     * </ol>
     */
    private String uploadToCloudinary(String localFilePath) {
        File file = new File(localFilePath);
        if (!file.exists() || !file.isFile()) {
            throw new IllegalArgumentException(
                    "Image file not found at path: " + localFilePath);
        }

        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String signature = computeSignature(timestamp);

        String uploadUrl = String.format(UPLOAD_URL_TEMPLATE,
                cloudinaryProperties.getCloudName());

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new FileSystemResource(file));
        body.add("api_key", cloudinaryProperties.getApiKey());
        body.add("timestamp", timestamp);
        body.add("signature", signature);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity =
                new HttpEntity<>(body, headers);

        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.postForObject(
                uploadUrl, requestEntity, Map.class);

        if (response == null || !response.containsKey("secure_url")) {
            throw new RuntimeException(
                    "Cloudinary upload failed — no secure_url in response. Response: " + response);
        }

        return (String) response.get("secure_url");
    }

    /**
     * Computes the HMAC-SHA1 signature required by Cloudinary's signed upload API.
     *
     * <p>Formula: {@code SHA1("timestamp=<ts>" + apiSecret)} encoded as lowercase hex.
     * Uses {@code java.security.MessageDigest} — no external library required.
     */
    private String computeSignature(String timestamp) {
        try {
            String toSign = "timestamp=" + timestamp + cloudinaryProperties.getApiSecret();
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] hash = digest.digest(toSign.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to compute Cloudinary upload signature", e);
        }
    }
}
