package com.ibm.claimagent.notification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Confirmation of a sent notification")
public class NotificationResponse {

    @Schema(description = "Unique notification identifier", example = "NOTIF-A1B2C3D4")
    private String notificationId;

    @Schema(description = "Claim ID for correlation", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @Schema(description = "Notification delivery status", example = "SENT", allowableValues = {"SENT", "FAILED"})
    private String status;

    @Schema(description = "Channel used", example = "EMAIL")
    private String channel;

    @Schema(description = "Timestamp when notification was sent (ISO-8601)", example = "2025-01-15T14:35:00Z")
    private String sentAt;

    @Schema(description = "Full notification message text sent to the recipient")
    private String message;
}
