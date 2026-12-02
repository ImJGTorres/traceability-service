package com.pragma.powerup.infrastructure.security;

import com.pragma.powerup.application.dto.response.EfficiencyReportResponseDto;
import com.pragma.powerup.application.handler.IEfficiencyHandler;
import com.pragma.powerup.infrastructure.input.rest.EfficiencyRestController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = EfficiencyRestController.class)
@Import({SecurityConfiguration.class, SecurityConfigurationTest.JwtTestConfiguration.class})
class EfficiencySecurityTest {
    private static final String EFFICIENCY_URL = "/api/v1/traces/restaurants/1/efficiency";
    private static final String AUTHORIZATION = "Authorization";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IEfficiencyHandler efficiencyHandler;

    private String bearerTokenFor(Long userId, String role) {
        return "Bearer " + JwtTestTokens.tokenFor(JwtTestTokens.SECRET, userId, role);
    }

    @Test
    void getEfficiencyWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get(EFFICIENCY_URL)).andExpect(status().isUnauthorized());

        verifyNoInteractions(efficiencyHandler);
    }

    @Test
    void getEfficiencyWithAnOwnerReturns200() throws Exception {
        when(efficiencyHandler.findRestaurantEfficiency(1L))
                .thenReturn(new EfficiencyReportResponseDto(List.of(), List.of()));

        mockMvc.perform(get(EFFICIENCY_URL).header(AUTHORIZATION, bearerTokenFor(1L, "OWNER")))
                .andExpect(status().isOk());

        verify(efficiencyHandler).findRestaurantEfficiency(1L);
    }

    @ParameterizedTest
    @ValueSource(strings = {"CLIENT", "EMPLOYEE", "ADMIN"})
    void getEfficiencyWithAnyOtherRoleReturns403(String role) throws Exception {
        mockMvc.perform(get(EFFICIENCY_URL).header(AUTHORIZATION, bearerTokenFor(24L, role)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(efficiencyHandler);
    }
}
