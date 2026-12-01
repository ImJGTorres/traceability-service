package com.pragma.powerup.application.handler;

import com.pragma.powerup.application.dto.request.TraceRequestDto;
import com.pragma.powerup.application.dto.response.TraceResponseDto;

import java.util.List;

public interface ITraceHandler {

    void registerTrace(TraceRequestDto traceRequestDto);

    List<TraceResponseDto> findOrderTraces(Long orderId, Long clientId);
}
