package com.ibm.claimagent.claims;

import com.ibm.claimagent.claims.dto.*;
import com.ibm.claimagent.common.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClaimsService {

    private final ClaimStore claimStore;

    public FnolResponse submitFnol(FnolRequest request) {
        String claimId = UUID.randomUUID().toString();
        Claim claim = Claim.builder()
                .claimId(claimId)
                .policyId(request.getPolicyId())
                .customerId(request.getCustomerId())
                .incidentType(request.getIncidentType())
                .lossDate(request.getLossDate())
                .description(request.getDescription())
                .lossLocation(request.getLossLocation())
                .status("SUBMITTED")
                .createdAt(Instant.now().toString())
                .documents(List.of())
                .damagePhotos(request.getDamagePhotos() != null ? request.getDamagePhotos() : new ArrayList<>())
                .build();
        claimStore.save(claim);
        return FnolResponse.builder()
                .claimId(claimId)
                .status("SUBMITTED")
                .message("Claim submitted successfully. Your claim ID is " + claimId)
                .build();
    }

    public ClaimResponse getClaim(String claimId) {
        Claim claim = requireClaim(claimId);
        List<DocumentResponse> docs = claimStore.getDocuments(claimId).stream()
                .map(d -> DocumentResponse.builder()
                        .documentId(d.getDocumentId())
                        .claimId(d.getClaimId())
                        .documentType(d.getDocumentType())
                        .fileUrl(d.getFileUrl())
                        .description(d.getDescription())
                        .status(d.getStatus())
                        .uploadedAt(d.getUploadedAt())
                        .build())
                .collect(Collectors.toList());

        return ClaimResponse.builder()
                .claimId(claim.getClaimId())
                .policyId(claim.getPolicyId())
                .customerId(claim.getCustomerId())
                .incidentType(claim.getIncidentType())
                .lossDate(claim.getLossDate())
                .description(claim.getDescription())
                .lossLocation(claim.getLossLocation())
                .status(claim.getStatus())
                .createdAt(claim.getCreatedAt())
                .documents(docs)
                .damagePhotos(claim.getDamagePhotos())
                .build();
    }

    public DocumentResponse addDocument(String claimId, DocumentRequest request) {
        requireClaim(claimId);
        String documentId = "DOC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        ClaimDocument doc = ClaimDocument.builder()
                .documentId(documentId)
                .claimId(claimId)
                .documentType(request.getDocumentType())
                .fileUrl(request.getFileUrl())
                .description(request.getDescription())
                .status("RECEIVED")
                .uploadedAt(Instant.now().toString())
                .build();
        claimStore.addDocument(claimId, doc);
        return DocumentResponse.builder()
                .documentId(documentId)
                .claimId(claimId)
                .documentType(request.getDocumentType())
                .fileUrl(request.getFileUrl())
                .description(request.getDescription())
                .status("RECEIVED")
                .uploadedAt(doc.getUploadedAt())
                .build();
    }

    private Claim requireClaim(String claimId) {
        Claim claim = claimStore.findById(claimId);
        if (claim == null) {
            throw new ResourceNotFoundException("CLAIM_NOT_FOUND",
                    "Claim " + claimId + " was not found", claimId);
        }
        return claim;
    }
}
