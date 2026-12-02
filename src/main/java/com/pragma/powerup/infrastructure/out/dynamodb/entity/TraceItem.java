package com.pragma.powerup.infrastructure.out.dynamodb.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.Instant;

@DynamoDbBean
@Getter
@Setter
@NoArgsConstructor
public class TraceItem {
    public static final String RESTAURANT_INDEX = "restaurant-index";

    private Long clientId;
    private Long restaurantId;
    private Long employeeId;
    private String previousStatus;
    private Instant occurredAt;
    private Long orderId;
    private String newStatus;

    @DynamoDbPartitionKey
    public Long getOrderId() {
        return orderId;
    }

    @DynamoDbSortKey
    public String getNewStatus() {
        return newStatus;
    }

    @DynamoDbSecondaryPartitionKey(indexNames = RESTAURANT_INDEX)
    public Long getRestaurantId() {
        return restaurantId;
    }

    @DynamoDbSecondarySortKey(indexNames = RESTAURANT_INDEX)
    public Instant getOccurredAt() {
        return occurredAt;
    }
}
