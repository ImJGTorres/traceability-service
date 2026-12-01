package com.pragma.powerup.infrastructure.out.dynamodb.mapper;

import com.pragma.powerup.domain.model.TraceModel;
import com.pragma.powerup.infrastructure.out.dynamodb.entity.TraceItem;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ITraceItemMapper {

    TraceItem toItem(TraceModel trace);

    TraceModel toModel(TraceItem item);

    List<TraceModel> toModelList(List<TraceItem> items);
}
