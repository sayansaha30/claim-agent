package com.ibm.claimagent.claims;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimDocument {
    private String documentId;
    private String claimId;
    private String documentType;
    private String fileUrl;
    private String description;
    private String status;
    private String uploadedAt;
}
