package com.pragma.powerup.application.mapper;

import com.pragma.powerup.application.dto.response.TraceResponseDto;
import com.pragma.powerup.domain.model.TraceModel;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ITraceResponseMapper {

    TraceResponseDto toResponse(TraceModel trace);

    List<TraceResponseDto> toResponseList(List<TraceModel> traces);
}
