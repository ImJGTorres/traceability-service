package com.pragma.powerup.infrastructure.out.dynamodb.configuration;

import com.pragma.powerup.infrastructure.out.dynamodb.entity.TraceItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.model.CreateTableEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.EnhancedGlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;

@Component
public class TraceTableInitializer {

    private final DynamoDbTable<TraceItem> traceTable;
    private final boolean createTable;

    public TraceTableInitializer(DynamoDbTable<TraceItem> traceTable,
                                 @Value("${traceability.dynamodb.create-table}") boolean createTable) {
        this.traceTable = traceTable;
        this.createTable = createTable;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void createTableIfMissing() {
        if (!createTable) {
            return;
        }
        try {
            traceTable.describeTable();
        } catch (ResourceNotFoundException exception) {
            traceTable.createTable(CreateTableEnhancedRequest.builder()
                    .globalSecondaryIndices(EnhancedGlobalSecondaryIndex.builder()
                            .indexName(TraceItem.RESTAURANT_INDEX)
                            .projection(projection -> projection.projectionType(ProjectionType.ALL))
                            .build())
                    .build());
        }
    }
}
