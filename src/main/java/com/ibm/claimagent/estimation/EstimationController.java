package com.ibm.claimagent.estimation;

import com.ibm.claimagent.common.ErrorResponse;
import com.ibm.claimagent.estimation.dto.EstimateRequest;
import com.ibm.claimagent.estimation.dto.EstimateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/estimate")
@RequiredArgsConstructor
@Tag(name = "estimation-service", description = "Repair cost estimation based on damage assessment and regional factors")
public class EstimationController {

    private final EstimationService estimationService;

    @PostMapping("/calculate")
    @Operation(
            summary = "Calculate repair cost estimate",
            operationId = "calculateEstimate",
            description = "Compute a detailed repair cost estimate using damage category, affected parts, vehicle info, and geographic region",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Estimate calculated",
                            content = @Content(schema = @Schema(implementation = EstimateResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<EstimateResponse> calculate(@Valid @RequestBody EstimateRequest request) {
        return ResponseEntity.ok(estimationService.calculate(request));
    }
}
