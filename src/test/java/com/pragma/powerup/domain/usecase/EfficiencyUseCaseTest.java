package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.model.EfficiencyReportModel;
import com.pragma.powerup.domain.model.EmployeeRankingModel;
import com.pragma.powerup.domain.model.OrderEfficiencyModel;
import com.pragma.powerup.domain.model.OrderStatus;
import com.pragma.powerup.domain.model.TraceModel;
import com.pragma.powerup.domain.spi.ITracePersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EfficiencyUseCaseTest {
    private static final Long RESTAURANT_ID = 1L;
    private static final Instant START = Instant.parse("2026-12-01T10:00:00Z");

    @Mock
    private ITracePersistencePort tracePersistencePort;

    @InjectMocks
    private EfficiencyUseCase efficiencyUseCase;

    private TraceModel trace(Long orderId, Long employeeId, OrderStatus previous, OrderStatus current,
                             long secondsAfterStart) {
        return new TraceModel(orderId, 21L, RESTAURANT_ID, employeeId, previous, current,
                START.plusSeconds(secondsAfterStart), null);
    }

    private List<TraceModel> deliveredOrder(Long orderId, Long employeeId, long totalSeconds) {
        return List.of(
                trace(orderId, null, null, OrderStatus.PENDING, 0),
                trace(orderId, employeeId, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, 10),
                trace(orderId, employeeId, OrderStatus.IN_PREPARATION, OrderStatus.READY, totalSeconds - 10),
                trace(orderId, employeeId, OrderStatus.READY, OrderStatus.DELIVERED, totalSeconds));
    }

    @SafeVarargs
    private List<TraceModel> join(List<TraceModel>... groups) {
        List<TraceModel> all = new ArrayList<>();
        for (List<TraceModel> group : groups) {
            all.addAll(group);
        }
        return all;
    }

    @Test
    void findRestaurantEfficiencyOfADeliveredOrderReturnsItsTotalSecondsAndEmployee() {
        when(tracePersistencePort.findTracesByRestaurantId(RESTAURANT_ID))
                .thenReturn(deliveredOrder(7L, 24L, 600));

        EfficiencyReportModel report = efficiencyUseCase.findRestaurantEfficiency(RESTAURANT_ID);

        OrderEfficiencyModel order = report.getOrders().get(0);
        assertAll(
                () -> assertEquals(1, report.getOrders().size()),
                () -> assertEquals(7L, order.getOrderId()),
                () -> assertEquals(24L, order.getEmployeeId()),
                () -> assertEquals(600L, order.getTotalSeconds())
        );
    }

    @Test
    void findRestaurantEfficiencyAveragesTheDeliveredOrdersOfEachEmployee() {
        when(tracePersistencePort.findTracesByRestaurantId(RESTAURANT_ID)).thenReturn(join(
                deliveredOrder(1L, 24L, 600), deliveredOrder(2L, 24L, 300)));

        EmployeeRankingModel ranking = efficiencyUseCase.findRestaurantEfficiency(RESTAURANT_ID)
                .getRanking().get(0);

        assertAll(
                () -> assertEquals(24L, ranking.getEmployeeId()),
                () -> assertEquals(450L, ranking.getAverageSeconds()),
                () -> assertEquals(2, ranking.getDeliveredOrders())
        );
    }

    @Test
    void findRestaurantEfficiencyRanksTheFastestEmployeeFirst() {
        when(tracePersistencePort.findTracesByRestaurantId(RESTAURANT_ID)).thenReturn(join(
                deliveredOrder(1L, 24L, 900), deliveredOrder(2L, 27L, 120)));

        List<EmployeeRankingModel> ranking = efficiencyUseCase.findRestaurantEfficiency(RESTAURANT_ID)
                .getRanking();

        assertAll(
                () -> assertEquals(27L, ranking.get(0).getEmployeeId()),
                () -> assertEquals(24L, ranking.get(1).getEmployeeId())
        );
    }

    @Test
    void findRestaurantEfficiencyIgnoresCancelledAndInProgressOrders() {
        List<TraceModel> cancelled = List.of(
                trace(2L, null, null, OrderStatus.PENDING, 0),
                trace(2L, null, OrderStatus.PENDING, OrderStatus.CANCELLED, 30));
        List<TraceModel> inProgress = List.of(
                trace(3L, null, null, OrderStatus.PENDING, 0),
                trace(3L, 24L, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, 10));
        when(tracePersistencePort.findTracesByRestaurantId(RESTAURANT_ID))
                .thenReturn(join(deliveredOrder(1L, 24L, 600), cancelled, inProgress));

        EfficiencyReportModel report = efficiencyUseCase.findRestaurantEfficiency(RESTAURANT_ID);

        assertAll(
                () -> assertEquals(1, report.getOrders().size()),
                () -> assertEquals(1L, report.getOrders().get(0).getOrderId())
        );
    }

    @Test
    void findRestaurantEfficiencyWithoutDeliveredOrdersReturnsEmptyLists() {
        when(tracePersistencePort.findTracesByRestaurantId(RESTAURANT_ID)).thenReturn(List.of());

        EfficiencyReportModel report = efficiencyUseCase.findRestaurantEfficiency(RESTAURANT_ID);

        assertAll(
                () -> assertTrue(report.getOrders().isEmpty()),
                () -> assertTrue(report.getRanking().isEmpty())
        );
    }
}
