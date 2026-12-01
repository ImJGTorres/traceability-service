package com.pragma.powerup.application.dto.response;

import com.pragma.powerup.domain.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TraceResponseDto {
    private Long orderId;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private Instant occurredAt;
    private Long secondsInPreviousStatus;
    private Long employeeId;
}
