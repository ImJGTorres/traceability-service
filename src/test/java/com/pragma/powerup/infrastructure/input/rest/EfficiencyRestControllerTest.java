package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.response.EfficiencyReportResponseDto;
import com.pragma.powerup.application.dto.response.EmployeeRankingResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.application.handler.IEfficiencyHandler;
import com.pragma.powerup.infrastructure.exceptionhandler.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class EfficiencyRestControllerTest {
    private static final String EFFICIENCY_URL = "/api/v1/traces/restaurants/1/efficiency";

    @Mock
    private IEfficiencyHandler efficiencyHandler;

    @InjectMocks
    private EfficiencyRestController efficiencyRestController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(efficiencyRestController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findRestaurantEfficiencyReturns200WithTheOrdersAndTheRanking() throws Exception {
        when(efficiencyHandler.findRestaurantEfficiency(1L)).thenReturn(new EfficiencyReportResponseDto(
                List.of(new OrderEfficiencyResponseDto(7L, 24L, 600L)),
                List.of(new EmployeeRankingResponseDto(24L, 600L, 1))));

        mockMvc.perform(get(EFFICIENCY_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders[0].orderId").value(7))
                .andExpect(jsonPath("$.orders[0].employeeId").value(24))
                .andExpect(jsonPath("$.orders[0].totalSeconds").value(600))
                .andExpect(jsonPath("$.ranking[0].employeeId").value(24))
                .andExpect(jsonPath("$.ranking[0].averageSeconds").value(600))
                .andExpect(jsonPath("$.ranking[0].deliveredOrders").value(1));
    }

    @Test
    void findRestaurantEfficiencyWithAnInvalidRestaurantIdReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/traces/restaurants/abc/efficiency"))
                .andExpect(status().isBadRequest());
    }
}
