package com.ibm.claimagent.claims;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ClaimStore {

    private final Map<String, Claim> claims = new HashMap<>();
    private final Map<String, List<ClaimDocument>> documents = new HashMap<>();

    public void save(Claim claim) {
        claims.put(claim.getClaimId(), claim);
        documents.putIfAbsent(claim.getClaimId(), new ArrayList<>());
    }

    public Claim findById(String claimId) {
        return claims.get(claimId);
    }

    public List<ClaimDocument> getDocuments(String claimId) {
        return documents.getOrDefault(claimId, new ArrayList<>());
    }

    public void addDocument(String claimId, ClaimDocument doc) {
        documents.computeIfAbsent(claimId, k -> new ArrayList<>()).add(doc);
    }
}
