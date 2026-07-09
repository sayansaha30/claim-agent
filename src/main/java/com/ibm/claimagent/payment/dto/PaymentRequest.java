package com.ibm.claimagent.payment.dto;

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
@Schema(description = "Request to initiate a payment for an approved claim")
public class PaymentRequest {

    @NotBlank
    @Schema(description = "Claim ID", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @NotBlank
    @Schema(description = "Customer ID", example = "CUST-001")
    private String customerId;

    @Schema(description = "Approved payout amount in USD", example = "5135.00")
    private double approvedAmount;

    @NotBlank
    @Schema(description = "Payment method", example = "BANK_TRANSFER",
            allowableValues = {"BANK_TRANSFER", "CHECK", "DIGITAL_WALLET"})
    private String paymentMethod;

    @Schema(description = "Account details for payment destination")
    private Map<String, String> accountDetails;
}
