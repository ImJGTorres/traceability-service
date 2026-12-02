package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.response.EfficiencyReportResponseDto;
import com.pragma.powerup.application.handler.IEfficiencyHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/traces/restaurants")
@RequiredArgsConstructor
public class EfficiencyRestController {

    private final IEfficiencyHandler efficiencyHandler;

    @Operation(summary = "Time of every delivered order of a restaurant and ranking of the average time per employee "
            + "(called by food-court-service, which checks that the restaurant belongs to the owner)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Delivered orders and ranking, fastest employee first"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token", content = @Content),
            @ApiResponse(responseCode = "403", description = "Only an owner can consult", content = @Content)
    })
    @GetMapping(value = "/{restaurantId}/efficiency", produces = "application/json")
    public ResponseEntity<EfficiencyReportResponseDto> findRestaurantEfficiency(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(efficiencyHandler.findRestaurantEfficiency(restaurantId));
    }
}
