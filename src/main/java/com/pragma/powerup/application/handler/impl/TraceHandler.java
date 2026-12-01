package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.TraceRequestDto;
import com.pragma.powerup.application.dto.response.TraceResponseDto;
import com.pragma.powerup.application.handler.ITraceHandler;
import com.pragma.powerup.application.mapper.ITraceRequestMapper;
import com.pragma.powerup.application.mapper.ITraceResponseMapper;
import com.pragma.powerup.domain.api.ITraceServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TraceHandler implements ITraceHandler {

    private final ITraceServicePort traceServicePort;
    private final ITraceRequestMapper traceRequestMapper;
    private final ITraceResponseMapper traceResponseMapper;

    @Override
    public void registerTrace(TraceRequestDto traceRequestDto) {
        traceServicePort.registerTrace(traceRequestMapper.toModel(traceRequestDto));
    }

    @Override
    public List<TraceResponseDto> findOrderTraces(Long orderId, Long clientId) {
        return traceResponseMapper.toResponseList(traceServicePort.findOrderTraces(orderId, clientId));
    }
}
