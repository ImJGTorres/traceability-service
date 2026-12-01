package com.pragma.powerup.infrastructure.security;

import com.pragma.powerup.application.dto.request.TraceRequestDto;
import com.pragma.powerup.application.handler.ITraceHandler;
import com.pragma.powerup.infrastructure.input.rest.TraceRestController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TraceRestController.class)
@Import({SecurityConfiguration.class, SecurityConfigurationTest.JwtTestConfiguration.class})
class SecurityConfigurationTest {
    private static final String TRACES_URL = "/api/v1/traces";
    private static final String ORDER_TRACES_URL = "/api/v1/traces/orders/7";
    private static final String AUTHORIZATION = "Authorization";
    private static final String VALID_TRACE_JSON = """
            {"orderId": 7, "clientId": 21, "restaurantId": 1, "newStatus": "PENDING"}
            """;

    @TestConfiguration
    static class JwtTestConfiguration {
        @Bean
        JwtTokenParser jwtTokenParser() {
            return new JwtTokenParser(JwtTestTokens.SECRET);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ITraceHandler traceHandler;

    private String bearerTokenFor(Long userId, String role) {
        return "Bearer " + JwtTestTokens.tokenFor(JwtTestTokens.SECRET, userId, role);
    }

    @Test
    void postTraceWithoutTokenReturns401AndNothingIsRegistered() throws Exception {
        mockMvc.perform(post(TRACES_URL).contentType(MediaType.APPLICATION_JSON).content(VALID_TRACE_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication is required: send a valid token"));

        verifyNoInteractions(traceHandler);
    }

    @Test
    void postTraceWithAnInvalidTokenReturns401() throws Exception {
        mockMvc.perform(post(TRACES_URL)
                        .header(AUTHORIZATION, "Bearer not-a-token")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TRACE_JSON))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(traceHandler);
    }

    @Test
    void postTraceWithATokenSignedWithAnotherSecretReturns401() throws Exception {
        String foreignToken = JwtTestTokens.tokenFor(JwtTestTokens.OTHER_SECRET, 21L, "CLIENT");

        mockMvc.perform(post(TRACES_URL)
                        .header(AUTHORIZATION, "Bearer " + foreignToken)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TRACE_JSON))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(traceHandler);
    }

    @Test
    void postTraceWithAnExpiredTokenReturns401() throws Exception {
        String expiredToken = JwtTestTokens.expiredTokenFor(JwtTestTokens.SECRET, 21L, "CLIENT");

        mockMvc.perform(post(TRACES_URL)
                        .header(AUTHORIZATION, "Bearer " + expiredToken)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TRACE_JSON))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(traceHandler);
    }

    @ParameterizedTest
    @ValueSource(strings = {"CLIENT", "EMPLOYEE"})
    void postTraceWithAClientOrAnEmployeeReturns201(String role) throws Exception {
        mockMvc.perform(post(TRACES_URL)
                        .header(AUTHORIZATION, bearerTokenFor(24L, role))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TRACE_JSON))
                .andExpect(status().isCreated());

        verify(traceHandler).registerTrace(any(TraceRequestDto.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"OWNER", "ADMIN"})
    void postTraceWithAnOwnerOrAnAdminReturns403(String role) throws Exception {
        mockMvc.perform(post(TRACES_URL)
                        .header(AUTHORIZATION, bearerTokenFor(1L, role))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TRACE_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You do not have permission to perform this action"));

        verifyNoInteractions(traceHandler);
    }

    @Test
    void getOrderTracesWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get(ORDER_TRACES_URL)).andExpect(status().isUnauthorized());

        verifyNoInteractions(traceHandler);
    }

    @ParameterizedTest
    @ValueSource(strings = {"EMPLOYEE", "OWNER", "ADMIN"})
    void getOrderTracesWithARoleThatIsNotClientReturns403(String role) throws Exception {
        mockMvc.perform(get(ORDER_TRACES_URL).header(AUTHORIZATION, bearerTokenFor(24L, role)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(traceHandler);
    }

    @Test
    void getOrderTracesWithAClientGivesTheHandlerTheUserIdOfTheToken() throws Exception {
        when(traceHandler.findOrderTraces(7L, 21L)).thenReturn(List.of());

        mockMvc.perform(get(ORDER_TRACES_URL).header(AUTHORIZATION, bearerTokenFor(21L, "CLIENT")))
                .andExpect(status().isOk());

        verify(traceHandler).findOrderTraces(7L, 21L);
    }
}
