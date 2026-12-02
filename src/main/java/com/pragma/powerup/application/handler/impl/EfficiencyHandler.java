package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.response.EfficiencyReportResponseDto;
import com.pragma.powerup.application.handler.IEfficiencyHandler;
import com.pragma.powerup.application.mapper.IEfficiencyResponseMapper;
import com.pragma.powerup.domain.api.IEfficiencyServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EfficiencyHandler implements IEfficiencyHandler {

    private final IEfficiencyServicePort efficiencyServicePort;
    private final IEfficiencyResponseMapper efficiencyResponseMapper;

    @Override
    public EfficiencyReportResponseDto findRestaurantEfficiency(Long restaurantId) {
        return efficiencyResponseMapper.toResponse(efficiencyServicePort.findRestaurantEfficiency(restaurantId));
    }
}
