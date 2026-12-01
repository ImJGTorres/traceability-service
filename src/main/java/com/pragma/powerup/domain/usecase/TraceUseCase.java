package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.ITraceServicePort;
import com.pragma.powerup.domain.exception.InvalidTraceException;
import com.pragma.powerup.domain.exception.TraceNotFoundException;
import com.pragma.powerup.domain.model.OrderStatus;
import com.pragma.powerup.domain.model.TraceModel;
import com.pragma.powerup.domain.spi.ITracePersistencePort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public class TraceUseCase implements ITraceServicePort {
    private static final String FIRST_TRACE_NOT_PENDING_MESSAGE = "The first trace of an order must be PENDING";
    private static final String SAME_STATUS_MESSAGE = "The new status must be different from the previous one";
    private static final String TRACE_NOT_FOUND_MESSAGE = "The requested order has no traces";

    private final ITracePersistencePort tracePersistencePort;
    private final Clock clock;

    public TraceUseCase(ITracePersistencePort tracePersistencePort, Clock clock) {
        this.tracePersistencePort = tracePersistencePort;
        this.clock = clock;
    }

    @Override
    public void registerTrace(TraceModel trace) {
        validateTransition(trace);
        trace.setOccurredAt(Instant.now(clock));
        tracePersistencePort.saveTrace(trace);
    }

    @Override
    public List<TraceModel> findOrderTraces(Long orderId, Long clientId) {
        List<TraceModel> traces = tracePersistencePort.findTracesByOrderId(orderId).stream()
                .sorted(Comparator.comparing(TraceModel::getOccurredAt))
                .toList();
        if (traces.isEmpty() || !clientId.equals(traces.get(0).getClientId())) {
            throw new TraceNotFoundException(TRACE_NOT_FOUND_MESSAGE);
        }
        calculateSecondsInPreviousStatus(traces);
        return traces;
    }

    private void validateTransition(TraceModel trace) {
        if (trace.getPreviousStatus() == null && trace.getNewStatus() != OrderStatus.PENDING) {
            throw new InvalidTraceException(FIRST_TRACE_NOT_PENDING_MESSAGE);
        }
        if (trace.getNewStatus() == trace.getPreviousStatus()) {
            throw new InvalidTraceException(SAME_STATUS_MESSAGE);
        }
    }

    private void calculateSecondsInPreviousStatus(List<TraceModel> traces) {
        for (int index = 1; index < traces.size(); index++) {
            long seconds = Duration.between(traces.get(index - 1).getOccurredAt(),
                    traces.get(index).getOccurredAt()).getSeconds();
            traces.get(index).setSecondsInPreviousStatus(seconds);
        }
    }
}
