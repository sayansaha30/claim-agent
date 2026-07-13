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

    /**
     * Appends a Cloudinary public URL to the claim's damage photo list.
     * Called after a successful image upload so the URL is permanently
     * associated with the claim and returned by GET /claims/{claimId}.
     *
     * <p>No-op if the claim does not exist in the store (defensive).
     *
     * @param claimId  the claim to attach the photo to
     * @param photoUrl public HTTPS URL of the uploaded damage image
     */
    public void addDamagePhoto(String claimId, String photoUrl) {
        Claim claim = claims.get(claimId);
        if (claim != null) {
            claim.getDamagePhotos().add(photoUrl);
        }
    }
}
