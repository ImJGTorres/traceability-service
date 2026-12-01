package com.pragma.powerup.application.mapper;

import com.pragma.powerup.application.dto.request.TraceRequestDto;
import com.pragma.powerup.domain.model.TraceModel;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ITraceRequestMapper {

    TraceModel toModel(TraceRequestDto traceRequestDto);
}
