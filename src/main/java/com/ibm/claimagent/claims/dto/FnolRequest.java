package com.ibm.claimagent.claims.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
@Schema(description = "First Notice of Loss request — initial incident report to open a new claim")
public class FnolRequest {

    @NotBlank
    @Schema(description = "Policy ID under which the claim is being filed", example = "POL-001")
    private String policyId;

    @NotBlank
    @Schema(description = "Customer ID of the insured", example = "CUST-001")
    private String customerId;

    @NotBlank
    @Schema(description = "Type of incident", example = "COLLISION", allowableValues = {"COLLISION", "HAIL", "FLOOD", "FIRE", "THEFT", "REAR_COLLISION", "SIDE_IMPACT"})
    private String incidentType;

    @NotBlank
    @Schema(description = "Date of the loss (ISO-8601)", example = "2025-01-15")
    private String lossDate;

    @NotBlank
    @Schema(description = "Description of the incident", example = "Front-end collision at intersection")
    private String description;

    @Schema(description = "Location where the loss occurred", example = "123 Main St, Boston, MA")
    private String lossLocation;

    @Schema(description = "URLs of damage photos submitted at FNOL time", example = "[\"https://storage.example.com/claims/img-001.jpg\"]")
    @Builder.Default
    private List<String> damagePhotos = new ArrayList<>();
}
