package com.pragma.powerup.infrastructure.out.dynamodb.adapter;

import com.pragma.powerup.domain.model.TraceModel;
import com.pragma.powerup.domain.spi.ITracePersistencePort;
import com.pragma.powerup.infrastructure.out.dynamodb.entity.TraceItem;
import com.pragma.powerup.infrastructure.out.dynamodb.mapper.ITraceItemMapper;
import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;

@RequiredArgsConstructor
public class DynamoDbTraceAdapter implements ITracePersistencePort {

    private final DynamoDbTable<TraceItem> traceTable;
    private final ITraceItemMapper traceItemMapper;

    @Override
    public void saveTrace(TraceModel trace) {
        traceTable.putItem(traceItemMapper.toItem(trace));
    }

    @Override
    public List<TraceModel> findTracesByOrderId(Long orderId) {
        QueryConditional query = QueryConditional.keyEqualTo(Key.builder().partitionValue(orderId).build());
        return traceItemMapper.toModelList(traceTable.query(query).items().stream().toList());
    }

    @Override
    public List<TraceModel> findTracesByRestaurantId(Long restaurantId) {
        QueryConditional query = QueryConditional.keyEqualTo(Key.builder().partitionValue(restaurantId).build());
        List<TraceItem> items = traceTable.index(TraceItem.RESTAURANT_INDEX).query(query).stream()
                .flatMap(page -> page.items().stream())
                .toList();
        return traceItemMapper.toModelList(items);
    }
}
