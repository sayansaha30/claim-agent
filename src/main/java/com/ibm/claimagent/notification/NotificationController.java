package com.ibm.claimagent.notification;

import com.ibm.claimagent.common.ErrorResponse;
import com.ibm.claimagent.notification.dto.NotificationRequest;
import com.ibm.claimagent.notification.dto.NotificationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Tag(name = "notification-service", description = "Policyholder notifications for claim events")
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    @Operation(
            summary = "Send claim event notification",
            operationId = "sendNotification",
            description = "Send a notification to the policyholder for a key claim lifecycle event (submission, approval, rejection, payment).",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Notification sent",
                            content = @Content(schema = @Schema(implementation = NotificationResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<NotificationResponse> send(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.ok(notificationService.send(request));
    }
}
