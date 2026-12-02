package com.pragma.powerup.infrastructure.configuration;

import com.pragma.powerup.domain.api.IEfficiencyServicePort;
import com.pragma.powerup.domain.api.ITraceServicePort;
import com.pragma.powerup.domain.spi.ITracePersistencePort;
import com.pragma.powerup.domain.usecase.EfficiencyUseCase;
import com.pragma.powerup.domain.usecase.TraceUseCase;
import com.pragma.powerup.infrastructure.out.dynamodb.adapter.DynamoDbTraceAdapter;
import com.pragma.powerup.infrastructure.out.dynamodb.entity.TraceItem;
import com.pragma.powerup.infrastructure.out.dynamodb.mapper.ITraceItemMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;

import java.time.Clock;

@Configuration
public class BeanConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public ITracePersistencePort tracePersistencePort(DynamoDbTable<TraceItem> traceTable,
                                                      ITraceItemMapper traceItemMapper) {
        return new DynamoDbTraceAdapter(traceTable, traceItemMapper);
    }

    @Bean
    public ITraceServicePort traceServicePort(ITracePersistencePort tracePersistencePort, Clock clock) {
        return new TraceUseCase(tracePersistencePort, clock);
    }

    @Bean
    public IEfficiencyServicePort efficiencyServicePort(ITracePersistencePort tracePersistencePort) {
        return new EfficiencyUseCase(tracePersistencePort);
    }
}
