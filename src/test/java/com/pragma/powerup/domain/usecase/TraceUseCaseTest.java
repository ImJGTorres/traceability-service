package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.exception.InvalidTraceException;
import com.pragma.powerup.domain.exception.TraceNotFoundException;
import com.pragma.powerup.domain.model.OrderStatus;
import com.pragma.powerup.domain.model.TraceModel;
import com.pragma.powerup.domain.spi.ITracePersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceUseCaseTest {
    private static final Long ORDER_ID = 7L;
    private static final Long CLIENT_ID = 21L;
    private static final Long OTHER_CLIENT_ID = 99L;
    private static final Long RESTAURANT_ID = 1L;
    private static final Long EMPLOYEE_ID = 24L;
    private static final Instant NOW = Instant.parse("2026-11-27T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Mock
    private ITracePersistencePort tracePersistencePort;

    private TraceUseCase traceUseCase;

    @BeforeEach
    void setUp() {
        traceUseCase = new TraceUseCase(tracePersistencePort, CLOCK);
    }

    private TraceModel buildNewTrace(OrderStatus previousStatus, OrderStatus newStatus) {
        TraceModel trace = new TraceModel();
        trace.setOrderId(ORDER_ID);
        trace.setClientId(CLIENT_ID);
        trace.setRestaurantId(RESTAURANT_ID);
        trace.setEmployeeId(EMPLOYEE_ID);
        trace.setPreviousStatus(previousStatus);
        trace.setNewStatus(newStatus);
        return trace;
    }

    private TraceModel buildStoredTrace(Long clientId, OrderStatus previousStatus, OrderStatus newStatus,
                                        Instant occurredAt) {
        TraceModel trace = buildNewTrace(previousStatus, newStatus);
        trace.setClientId(clientId);
        trace.setOccurredAt(occurredAt);
        return trace;
    }

    @Test
    void registerTraceWithoutPreviousStatusSavesTheFirstPendingTraceWithTheClockTime() {
        traceUseCase.registerTrace(buildNewTrace(null, OrderStatus.PENDING));

        ArgumentCaptor<TraceModel> traceCaptor = ArgumentCaptor.forClass(TraceModel.class);
        verify(tracePersistencePort).saveTrace(traceCaptor.capture());
        assertAll(
                () -> assertEquals(OrderStatus.PENDING, traceCaptor.getValue().getNewStatus()),
                () -> assertNull(traceCaptor.getValue().getPreviousStatus()),
                () -> assertEquals(NOW, traceCaptor.getValue().getOccurredAt())
        );
    }

    @Test
    void registerTraceWithAPreviousStatusSavesTheChangeWithTheClockTime() {
        traceUseCase.registerTrace(buildNewTrace(OrderStatus.PENDING, OrderStatus.IN_PREPARATION));

        ArgumentCaptor<TraceModel> traceCaptor = ArgumentCaptor.forClass(TraceModel.class);
        verify(tracePersistencePort).saveTrace(traceCaptor.capture());
        assertAll(
                () -> assertEquals(OrderStatus.PENDING, traceCaptor.getValue().getPreviousStatus()),
                () -> assertEquals(OrderStatus.IN_PREPARATION, traceCaptor.getValue().getNewStatus()),
                () -> assertEquals(NOW, traceCaptor.getValue().getOccurredAt())
        );
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = "PENDING", mode = EnumSource.Mode.EXCLUDE)
    void registerTraceWithoutPreviousStatusThatIsNotPendingThrowsInvalidTraceException(OrderStatus status) {
        InvalidTraceException exception = assertThrows(InvalidTraceException.class,
                () -> traceUseCase.registerTrace(buildNewTrace(null, status)));

        assertEquals("The first trace of an order must be PENDING", exception.getMessage());
        verify(tracePersistencePort, never()).saveTrace(any(TraceModel.class));
    }

    @Test
    void registerTraceWhenTheNewStatusIsTheSameAsThePreviousOneThrowsInvalidTraceException() {
        InvalidTraceException exception = assertThrows(InvalidTraceException.class,
                () -> traceUseCase.registerTrace(buildNewTrace(OrderStatus.READY, OrderStatus.READY)));

        assertEquals("The new status must be different from the previous one", exception.getMessage());
        verify(tracePersistencePort, never()).saveTrace(any(TraceModel.class));
    }

    @Test
    void findOrderTracesReturnsThemInTimeOrderWithTheSecondsSpentSinceThePreviousStatus() {
        TraceModel pending = buildStoredTrace(CLIENT_ID, null, OrderStatus.PENDING, NOW);
        TraceModel inPreparation = buildStoredTrace(CLIENT_ID, OrderStatus.PENDING,
                OrderStatus.IN_PREPARATION, NOW.plusSeconds(60));
        TraceModel ready = buildStoredTrace(CLIENT_ID, OrderStatus.IN_PREPARATION,
                OrderStatus.READY, NOW.plusSeconds(150));
        when(tracePersistencePort.findTracesByOrderId(ORDER_ID)).thenReturn(List.of(ready, pending, inPreparation));

        List<TraceModel> result = traceUseCase.findOrderTraces(ORDER_ID, CLIENT_ID);

        assertAll(
                () -> assertEquals(3, result.size()),
                () -> assertEquals(OrderStatus.PENDING, result.get(0).getNewStatus()),
                () -> assertNull(result.get(0).getSecondsInPreviousStatus()),
                () -> assertEquals(OrderStatus.IN_PREPARATION, result.get(1).getNewStatus()),
                () -> assertEquals(60L, result.get(1).getSecondsInPreviousStatus()),
                () -> assertEquals(OrderStatus.READY, result.get(2).getNewStatus()),
                () -> assertEquals(90L, result.get(2).getSecondsInPreviousStatus())
        );
    }

    @Test
    void findOrderTracesOfAnotherClientThrowsTraceNotFoundExceptionSoTheOrderIsNotRevealed() {
        TraceModel pending = buildStoredTrace(OTHER_CLIENT_ID, null, OrderStatus.PENDING, NOW);
        when(tracePersistencePort.findTracesByOrderId(ORDER_ID)).thenReturn(List.of(pending));

        TraceNotFoundException exception = assertThrows(TraceNotFoundException.class,
                () -> traceUseCase.findOrderTraces(ORDER_ID, CLIENT_ID));

        assertEquals("The requested order has no traces", exception.getMessage());
    }

    @Test
    void findOrderTracesWithoutRecordsThrowsTraceNotFoundException() {
        when(tracePersistencePort.findTracesByOrderId(ORDER_ID)).thenReturn(List.of());

        assertThrows(TraceNotFoundException.class, () -> traceUseCase.findOrderTraces(ORDER_ID, CLIENT_ID));
    }
}
