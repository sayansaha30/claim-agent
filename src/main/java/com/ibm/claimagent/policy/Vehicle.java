package com.ibm.claimagent.policy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Vehicle covered by the policy")
public class Vehicle {

    @Schema(description = "Vehicle manufacturer", example = "Toyota")
    private String make;

    @Schema(description = "Vehicle model name", example = "Camry")
    private String model;

    @Schema(description = "Model year", example = "2022")
    private int year;

    @Schema(description = "Vehicle Identification Number", example = "1HGBH41JXMN109186")
    private String vin;

    @Schema(description = "Vehicle body type", example = "SEDAN",
            allowableValues = {"SEDAN", "SUV", "TRUCK", "MOTORCYCLE", "VAN"})
    private String type;
}
