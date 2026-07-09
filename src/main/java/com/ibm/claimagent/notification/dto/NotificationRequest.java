package com.ibm.claimagent.notification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to send a notification to a policyholder")
public class NotificationRequest {

    @NotBlank
    @Schema(description = "Claim ID for correlation", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @NotBlank
    @Schema(description = "Customer ID", example = "CUST-001")
    private String customerId;

    @NotBlank
    @Schema(description = "Notification channel", example = "EMAIL",
            allowableValues = {"EMAIL", "SMS", "PUSH"})
    private String channel;

    @NotBlank
    @Schema(description = "Claim event type triggering the notification", example = "CLAIM_APPROVED",
            allowableValues = {"CLAIM_SUBMITTED", "CLAIM_APPROVED", "CLAIM_REJECTED", "PAYMENT_INITIATED"})
    private String eventType;

    @NotBlank
    @Schema(description = "Recipient contact (email address, phone number, or device token)", example = "jane.doe@example.com")
    private String recipientContact;

    @Schema(description = "Additional event-specific data used to populate the notification message",
            example = "{\"approvedAmount\": \"5135.00\", \"paymentMethod\": \"BANK_TRANSFER\", \"estimatedArrival\": \"2025-01-18\"}")
    private Map<String, String> additionalData;
}
