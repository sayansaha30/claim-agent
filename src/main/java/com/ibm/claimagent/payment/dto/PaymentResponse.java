package com.ibm.claimagent.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payment initiation confirmation")
public class PaymentResponse {

    @Schema(description = "Claim ID", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @Schema(description = "Unique payment identifier", example = "PAY-A1B2C3D4")
    private String paymentId;

    @Schema(description = "Payment status", example = "INITIATED", allowableValues = {"INITIATED", "FAILED"})
    private String status;

    @Schema(description = "Amount being disbursed in USD", example = "5135.00")
    private double amount;

    @Schema(description = "Payment method used", example = "BANK_TRANSFER")
    private String paymentMethod;

    @Schema(description = "Estimated arrival date (ISO-8601)", example = "2025-01-18")
    private String estimatedArrival;

    @Schema(description = "Transaction reference number", example = "TXN-1705329123456")
    private String transactionRef;
}
