package com.pragma.powerup.infrastructure.out.dynamodb.adapter;

import com.pragma.powerup.domain.model.TraceModel;
import com.pragma.powerup.infrastructure.out.dynamodb.entity.TraceItem;
import com.pragma.powerup.infrastructure.out.dynamodb.mapper.ITraceItemMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.core.pagination.sync.SdkIterable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DynamoDbTraceAdapterTest {
    private static final Long ORDER_ID = 7L;

    @Mock
    private DynamoDbTable<TraceItem> traceTable;

    @Mock
    private ITraceItemMapper traceItemMapper;

    @InjectMocks
    private DynamoDbTraceAdapter dynamoDbTraceAdapter;

    @Test
    void saveTraceStoresTheMappedItemInTheTable() {
        TraceModel trace = new TraceModel();
        TraceItem item = new TraceItem();
        when(traceItemMapper.toItem(trace)).thenReturn(item);

        dynamoDbTraceAdapter.saveTrace(trace);

        verify(traceTable).putItem(item);
    }

    @Test
    void findTracesByOrderIdQueriesTheTableAndReturnsTheMappedTraces() {
        TraceItem item = new TraceItem();
        PageIterable<TraceItem> pages = org.mockito.Mockito.mock(PageIterable.class);
        when(pages.items()).thenReturn(() -> List.of(item).iterator());
        when(traceTable.query(any(QueryConditional.class))).thenReturn(pages);
        List<TraceModel> expectedTraces = List.of(new TraceModel());
        when(traceItemMapper.toModelList(List.of(item))).thenReturn(expectedTraces);

        List<TraceModel> result = dynamoDbTraceAdapter.findTracesByOrderId(ORDER_ID);

        assertSame(expectedTraces, result);
    }

    @Test
    void findTracesByRestaurantIdQueriesTheRestaurantIndexAndReturnsTheMappedTraces() {
        TraceItem item = new TraceItem();
        DynamoDbIndex<TraceItem> restaurantIndex = org.mockito.Mockito.mock(DynamoDbIndex.class);
        SdkIterable<Page<TraceItem>> pages = () -> List.of(Page.create(List.of(item))).iterator();
        when(traceTable.index("restaurant-index")).thenReturn(restaurantIndex);
        when(restaurantIndex.query(any(QueryConditional.class))).thenReturn(pages);
        List<TraceModel> expectedTraces = List.of(new TraceModel());
        when(traceItemMapper.toModelList(List.of(item))).thenReturn(expectedTraces);

        List<TraceModel> result = dynamoDbTraceAdapter.findTracesByRestaurantId(1L);

        assertSame(expectedTraces, result);
    }
}
