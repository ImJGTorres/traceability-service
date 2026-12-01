package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.TraceRequestDto;
import com.pragma.powerup.application.dto.response.TraceResponseDto;
import com.pragma.powerup.application.handler.ITraceHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/traces")
@RequiredArgsConstructor
public class TraceRestController {

    private final ITraceHandler traceHandler;

    @Operation(summary = "Register a state change of an order (called by food-court-service)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Trace registered", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid data or invalid state change",
                    content = @Content),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token", content = @Content),
            @ApiResponse(responseCode = "403", description = "Only a client or an employee can register",
                    content = @Content)
    })
    @PostMapping(consumes = "application/json")
    public ResponseEntity<Void> registerTrace(@Valid @RequestBody TraceRequestDto traceRequestDto) {
        traceHandler.registerTrace(traceRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "List the state changes of one of my orders, with the seconds spent in each state")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "History of the order, oldest first"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token", content = @Content),
            @ApiResponse(responseCode = "403", description = "Only a client can consult", content = @Content),
            @ApiResponse(responseCode = "404", description = "The order has no traces for this client",
                    content = @Content)
    })
    @GetMapping(value = "/orders/{orderId}", produces = "application/json")
    public ResponseEntity<List<TraceResponseDto>> findOrderTraces(@PathVariable Long orderId,
                                                                  Authentication authentication) {
        return ResponseEntity.ok(traceHandler.findOrderTraces(orderId, getUserId(authentication)));
    }

    private Long getUserId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}
