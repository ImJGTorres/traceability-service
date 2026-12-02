package com.pragma.powerup.domain.api;

import com.pragma.powerup.domain.model.EfficiencyReportModel;

public interface IEfficiencyServicePort {

    EfficiencyReportModel findRestaurantEfficiency(Long restaurantId);
}
