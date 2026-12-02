package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.TraceModel;

import java.util.List;

public interface ITracePersistencePort {

    void saveTrace(TraceModel trace);

    List<TraceModel> findTracesByOrderId(Long orderId);

    List<TraceModel> findTracesByRestaurantId(Long restaurantId);
}
