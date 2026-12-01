package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.TraceRequestDto;
import com.pragma.powerup.application.dto.response.TraceResponseDto;
import com.pragma.powerup.application.mapper.ITraceRequestMapper;
import com.pragma.powerup.application.mapper.ITraceResponseMapper;
import com.pragma.powerup.domain.api.ITraceServicePort;
import com.pragma.powerup.domain.exception.InvalidTraceException;
import com.pragma.powerup.domain.exception.TraceNotFoundException;
import com.pragma.powerup.domain.model.OrderStatus;
import com.pragma.powerup.domain.model.TraceModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceHandlerTest {
    private static final Long ORDER_ID = 7L;
    private static final Long CLIENT_ID = 21L;

    @Mock
    private ITraceServicePort traceServicePort;

    @Mock
    private ITraceRequestMapper traceRequestMapper;

    @Mock
    private ITraceResponseMapper traceResponseMapper;

    @InjectMocks
    private TraceHandler traceHandler;

    @Test
    void registerTraceConvertsTheRequestAndRegistersTheTrace() {
        TraceRequestDto request = new TraceRequestDto();
        TraceModel trace = new TraceModel();
        when(traceRequestMapper.toModel(request)).thenReturn(trace);

        traceHandler.registerTrace(request);

        verify(traceServicePort).registerTrace(trace);
    }

    @Test
    void registerTraceWhenTheDomainRejectsTheTracePropagatesTheException() {
        TraceRequestDto request = new TraceRequestDto();
        TraceModel trace = new TraceModel();
        when(traceRequestMapper.toModel(request)).thenReturn(trace);
        org.mockito.Mockito.doThrow(new InvalidTraceException("The first trace of an order must be PENDING"))
                .when(traceServicePort).registerTrace(trace);

        assertThrows(InvalidTraceException.class, () -> traceHandler.registerTrace(request));
    }

    @Test
    void findOrderTracesReturnsTheMappedTracesOfTheOrder() {
        List<TraceModel> traces = List.of(new TraceModel());
        List<TraceResponseDto> expectedResponses = List.of(new TraceResponseDto());
        when(traceServicePort.findOrderTraces(ORDER_ID, CLIENT_ID)).thenReturn(traces);
        when(traceResponseMapper.toResponseList(traces)).thenReturn(expectedResponses);

        List<TraceResponseDto> result = traceHandler.findOrderTraces(ORDER_ID, CLIENT_ID);

        assertSame(expectedResponses, result);
    }

    @Test
    void findOrderTracesWhenTheOrderIsNotVisibleToTheClientPropagatesTheExceptionWithoutMapping() {
        when(traceServicePort.findOrderTraces(ORDER_ID, CLIENT_ID))
                .thenThrow(new TraceNotFoundException("The requested order has no traces"));

        assertThrows(TraceNotFoundException.class, () -> traceHandler.findOrderTraces(ORDER_ID, CLIENT_ID));

        verifyNoInteractions(traceResponseMapper);
    }
}
