package com.pragma.powerup.domain.api;

import com.pragma.powerup.domain.model.TraceModel;

import java.util.List;

public interface ITraceServicePort {

    void registerTrace(TraceModel trace);

    List<TraceModel> findOrderTraces(Long orderId, Long clientId);
}
