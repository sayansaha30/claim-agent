package com.ibm.claimagent.payment;

import com.ibm.claimagent.common.BusinessException;
import com.ibm.claimagent.payment.dto.PaymentRequest;
import com.ibm.claimagent.payment.dto.PaymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentStore paymentStore;

    public PaymentResponse initiate(PaymentRequest request) {
        if (request.getApprovedAmount() <= 0) {
            throw new BusinessException("INVALID_AMOUNT",
                    "Approved amount must be greater than zero", 422, request.getClaimId());
        }

        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String transactionRef = "TXN-" + System.currentTimeMillis();
        // Estimate 3 business days (simplified: +3 calendar days for demo)
        String estimatedArrival = LocalDate.now().plusDays(3).toString();
        String initiatedAt = Instant.now().toString();

        Payment payment = Payment.builder()
                .paymentId(paymentId)
                .claimId(request.getClaimId())
                .customerId(request.getCustomerId())
                .amount(request.getApprovedAmount())
                .paymentMethod(request.getPaymentMethod())
                .status("INITIATED")
                .transactionRef(transactionRef)
                .estimatedArrival(estimatedArrival)
                .initiatedAt(initiatedAt)
                .build();

        paymentStore.save(payment);

        return PaymentResponse.builder()
                .claimId(request.getClaimId())
                .paymentId(paymentId)
                .status("INITIATED")
                .amount(request.getApprovedAmount())
                .paymentMethod(request.getPaymentMethod())
                .estimatedArrival(estimatedArrival)
                .transactionRef(transactionRef)
                .build();
    }
}
