package com.ibm.claimagent.claims;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Claim {
    private String claimId;
    private String policyId;
    private String customerId;
    private String incidentType;
    private String lossDate;
    private String description;
    private String lossLocation;
    private String status;
    private String createdAt;
    private List<ClaimDocument> documents;
    @Builder.Default
    private List<String> damagePhotos = new ArrayList<>();
}
