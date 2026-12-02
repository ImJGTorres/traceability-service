package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.IEfficiencyServicePort;
import com.pragma.powerup.domain.model.EfficiencyReportModel;
import com.pragma.powerup.domain.model.EmployeeRankingModel;
import com.pragma.powerup.domain.model.OrderEfficiencyModel;
import com.pragma.powerup.domain.model.OrderStatus;
import com.pragma.powerup.domain.model.TraceModel;
import com.pragma.powerup.domain.spi.ITracePersistencePort;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class EfficiencyUseCase implements IEfficiencyServicePort {

    private final ITracePersistencePort tracePersistencePort;

    public EfficiencyUseCase(ITracePersistencePort tracePersistencePort) {
        this.tracePersistencePort = tracePersistencePort;
    }

    @Override
    public EfficiencyReportModel findRestaurantEfficiency(Long restaurantId) {
        List<TraceModel> traces = tracePersistencePort.findTracesByRestaurantId(restaurantId);
        List<OrderEfficiencyModel> orders = traces.stream()
                .collect(Collectors.groupingBy(TraceModel::getOrderId))
                .values().stream()
                .map(this::buildOrderEfficiency)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(OrderEfficiencyModel::getOrderId))
                .toList();
        return new EfficiencyReportModel(orders, buildRanking(orders));
    }

    private Optional<OrderEfficiencyModel> buildOrderEfficiency(List<TraceModel> orderTraces) {
        Optional<TraceModel> pending = findTraceWithStatus(orderTraces, OrderStatus.PENDING);
        Optional<TraceModel> inPreparation = findTraceWithStatus(orderTraces, OrderStatus.IN_PREPARATION);
        Optional<TraceModel> delivered = findTraceWithStatus(orderTraces, OrderStatus.DELIVERED);
        if (pending.isEmpty() || inPreparation.isEmpty() || delivered.isEmpty()) {
            return Optional.empty();
        }
        long totalSeconds = Duration.between(pending.get().getOccurredAt(), delivered.get().getOccurredAt())
                .getSeconds();
        return Optional.of(new OrderEfficiencyModel(delivered.get().getOrderId(),
                inPreparation.get().getEmployeeId(), totalSeconds));
    }

    private Optional<TraceModel> findTraceWithStatus(List<TraceModel> orderTraces, OrderStatus status) {
        return orderTraces.stream().filter(trace -> trace.getNewStatus() == status).findFirst();
    }

    private List<EmployeeRankingModel> buildRanking(List<OrderEfficiencyModel> orders) {
        Map<Long, List<OrderEfficiencyModel>> ordersByEmployee = orders.stream()
                .collect(Collectors.groupingBy(OrderEfficiencyModel::getEmployeeId));
        return ordersByEmployee.entrySet().stream()
                .map(entry -> buildEmployeeRanking(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(EmployeeRankingModel::getAverageSeconds)
                        .thenComparing(EmployeeRankingModel::getEmployeeId))
                .toList();
    }

    private EmployeeRankingModel buildEmployeeRanking(Long employeeId, List<OrderEfficiencyModel> employeeOrders) {
        long totalSeconds = employeeOrders.stream().mapToLong(OrderEfficiencyModel::getTotalSeconds).sum();
        return new EmployeeRankingModel(employeeId, totalSeconds / employeeOrders.size(), employeeOrders.size());
    }
}
