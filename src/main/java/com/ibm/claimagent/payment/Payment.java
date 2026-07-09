package com.ibm.claimagent.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    private String paymentId;
    private String claimId;
    private String customerId;
    private double amount;
    private String paymentMethod;
    private String status;
    private String transactionRef;
    private String estimatedArrival;
    private String initiatedAt;
}
