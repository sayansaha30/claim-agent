package com.ibm.claimagent.payment;

import com.ibm.claimagent.common.ErrorResponse;
import com.ibm.claimagent.payment.dto.PaymentRequest;
import com.ibm.claimagent.payment.dto.PaymentResponse;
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
@RequestMapping("/payments")
@RequiredArgsConstructor
@Tag(name = "payment-service", description = "Payment disbursement initiation for approved claims")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate")
    @Operation(
            summary = "Initiate claim payment",
            operationId = "initiatePayment",
            description = "Initiate a payment disbursement for an approved claim. Only call this after adjudication returns APPROVED.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Payment initiated",
                            content = @Content(schema = @Schema(implementation = PaymentResponse.class))),
                    @ApiResponse(responseCode = "422", description = "Invalid amount",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<PaymentResponse> initiate(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.initiate(request));
    }
}
