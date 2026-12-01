package com.pragma.powerup.infrastructure.out.dynamodb.configuration;

import com.pragma.powerup.infrastructure.out.dynamodb.entity.TraceItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TraceTableInitializerTest {

    @Mock
    private DynamoDbTable<TraceItem> traceTable;

    @Test
    void createTableIfMissingCreatesTheTableWhenItDoesNotExist() {
        doThrow(ResourceNotFoundException.builder().message("Table not found").build())
                .when(traceTable).describeTable();
        TraceTableInitializer initializer = new TraceTableInitializer(traceTable, true);

        initializer.createTableIfMissing();

        verify(traceTable).createTable();
    }

    @Test
    void createTableIfMissingDoesNotCreateTheTableWhenItAlreadyExists() {
        TraceTableInitializer initializer = new TraceTableInitializer(traceTable, true);

        initializer.createTableIfMissing();

        verify(traceTable, never()).createTable();
    }

    @Test
    void createTableIfMissingDoesNothingWhenCreationIsDisabled() {
        TraceTableInitializer initializer = new TraceTableInitializer(traceTable, false);

        initializer.createTableIfMissing();

        verify(traceTable, never()).describeTable();
        verify(traceTable, never()).createTable();
    }
}
