package com.pragma.powerup.infrastructure.out.dynamodb.configuration;

import com.pragma.powerup.infrastructure.out.dynamodb.entity.TraceItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.model.CreateTableEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TraceTableInitializerTest {

    @Mock
    private DynamoDbTable<TraceItem> traceTable;

    @Test
    void createTableIfMissingCreatesTheTableWithTheRestaurantIndexWhenItDoesNotExist() {
        doThrow(ResourceNotFoundException.builder().message("Table not found").build())
                .when(traceTable).describeTable();
        TraceTableInitializer initializer = new TraceTableInitializer(traceTable, true);

        initializer.createTableIfMissing();

        ArgumentCaptor<CreateTableEnhancedRequest> requestCaptor =
                ArgumentCaptor.forClass(CreateTableEnhancedRequest.class);
        verify(traceTable).createTable(requestCaptor.capture());
        assertEquals("restaurant-index", requestCaptor.getValue().globalSecondaryIndices().iterator().next().indexName());
    }

    @Test
    void createTableIfMissingDoesNotCreateTheTableWhenItAlreadyExists() {
        TraceTableInitializer initializer = new TraceTableInitializer(traceTable, true);

        initializer.createTableIfMissing();

        verify(traceTable, never()).createTable(any(CreateTableEnhancedRequest.class));
    }

    @Test
    void createTableIfMissingDoesNothingWhenCreationIsDisabled() {
        TraceTableInitializer initializer = new TraceTableInitializer(traceTable, false);

        initializer.createTableIfMissing();

        verify(traceTable, never()).describeTable();
        verify(traceTable, never()).createTable(any(CreateTableEnhancedRequest.class));
    }
}
