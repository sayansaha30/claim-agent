package com.ibm.claimagent.notification;

import com.ibm.claimagent.notification.dto.NotificationRequest;
import com.ibm.claimagent.notification.dto.NotificationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final Map<String, NotificationResponse> store = new HashMap<>();

    public NotificationResponse send(NotificationRequest request) {
        String notificationId = "NOTIF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String message = buildMessage(request);
        String sentAt = Instant.now().toString();

        NotificationResponse response = NotificationResponse.builder()
                .notificationId(notificationId)
                .claimId(request.getClaimId())
                .status("SENT")
                .channel(request.getChannel())
                .sentAt(sentAt)
                .message(message)
                .build();

        store.put(notificationId, response);

        log.info("NOTIFICATION SENT | claimId={} | channel={} | event={} | recipient={} | message={}",
                request.getClaimId(),
                request.getChannel(),
                request.getEventType(),
                request.getRecipientContact(),
                message);

        return response;
    }

    private String buildMessage(NotificationRequest request) {
        Map<String, String> data = request.getAdditionalData() != null
                ? request.getAdditionalData() : new HashMap<>();

        return switch (request.getEventType().toUpperCase()) {
            case "CLAIM_SUBMITTED" -> String.format(
                    "Your claim %s has been successfully submitted. We will begin processing it shortly. " +
                    "You can track your claim status using your claim ID.",
                    request.getClaimId());
            case "CLAIM_APPROVED" -> String.format(
                    "Great news! Your claim %s has been approved for $%s. " +
                    "Payment will be processed via %s and should arrive by %s.",
                    request.getClaimId(),
                    data.getOrDefault("approvedAmount", "N/A"),
                    data.getOrDefault("paymentMethod", "your selected method"),
                    data.getOrDefault("estimatedArrival", "within 3-5 business days"));
            case "CLAIM_REJECTED" -> String.format(
                    "We regret to inform you that your claim %s has been rejected. " +
                    "Reason: %s. Please contact your agent for further assistance.",
                    request.getClaimId(),
                    data.getOrDefault("rejectionReason", "See policy terms"));
            case "PAYMENT_INITIATED" -> String.format(
                    "Payment of $%s for claim %s has been initiated (Ref: %s). " +
                    "Expected arrival: %s.",
                    data.getOrDefault("amount", "N/A"),
                    request.getClaimId(),
                    data.getOrDefault("transactionRef", "N/A"),
                    data.getOrDefault("estimatedArrival", "within 3 business days"));
            default -> String.format("Update for claim %s: %s",
                    request.getClaimId(), request.getEventType());
        };
    }
}
