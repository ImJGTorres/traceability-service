package com.pragma.powerup.application.handler;

import com.pragma.powerup.application.dto.response.EfficiencyReportResponseDto;

public interface IEfficiencyHandler {

    EfficiencyReportResponseDto findRestaurantEfficiency(Long restaurantId);
}
