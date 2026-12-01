package com.pragma.powerup.application.dto.request;

import com.pragma.powerup.domain.model.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TraceRequestDto {
    @NotNull
    @Positive
    private Long orderId;

    @NotNull
    @Positive
    private Long clientId;

    @NotNull
    @Positive
    private Long restaurantId;

    @Positive
    private Long employeeId;

    private OrderStatus previousStatus;

    @NotNull
    private OrderStatus newStatus;
}
