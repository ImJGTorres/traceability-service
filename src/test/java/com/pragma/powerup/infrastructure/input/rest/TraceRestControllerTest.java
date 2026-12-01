package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.TraceRequestDto;
import com.pragma.powerup.application.dto.response.TraceResponseDto;
import com.pragma.powerup.application.handler.ITraceHandler;
import com.pragma.powerup.domain.exception.InvalidTraceException;
import com.pragma.powerup.domain.exception.TraceNotFoundException;
import com.pragma.powerup.domain.model.OrderStatus;
import com.pragma.powerup.infrastructure.exceptionhandler.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TraceRestControllerTest {
    private static final String TRACES_URL = "/api/v1/traces";
    private static final String ORDER_TRACES_URL = "/api/v1/traces/orders/7";
    private static final Long ORDER_ID = 7L;
    private static final Long CLIENT_ID = 21L;
    private static final String VALID_TRACE_JSON = """
            {"orderId": 7, "clientId": 21, "restaurantId": 1, "employeeId": 24,
             "previousStatus": "PENDING", "newStatus": "IN_PREPARATION"}
            """;

    @Mock
    private ITraceHandler traceHandler;

    @InjectMocks
    private TraceRestController traceRestController;

    private MockMvc mockMvc;
    private Authentication clientAuthentication;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(traceRestController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        clientAuthentication = new UsernamePasswordAuthenticationToken(CLIENT_ID, null, List.of());
    }

    @Test
    void registerTraceWithValidDataReturns201WithoutBodyAndHandsTheRequestToTheHandler() throws Exception {
        mockMvc.perform(post(TRACES_URL).contentType(MediaType.APPLICATION_JSON).content(VALID_TRACE_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().string(""));

        ArgumentCaptor<TraceRequestDto> requestCaptor = ArgumentCaptor.forClass(TraceRequestDto.class);
        verify(traceHandler).registerTrace(requestCaptor.capture());
        assertAll(
                () -> assertEquals(7L, requestCaptor.getValue().getOrderId()),
                () -> assertEquals(21L, requestCaptor.getValue().getClientId()),
                () -> assertEquals(1L, requestCaptor.getValue().getRestaurantId()),
                () -> assertEquals(24L, requestCaptor.getValue().getEmployeeId()),
                () -> assertEquals(OrderStatus.PENDING, requestCaptor.getValue().getPreviousStatus()),
                () -> assertEquals(OrderStatus.IN_PREPARATION, requestCaptor.getValue().getNewStatus())
        );
    }

    @Test
    void registerTraceWithoutTheRequiredFieldsReturns400ForEachOne() throws Exception {
        mockMvc.perform(post(TRACES_URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.orderId").exists())
                .andExpect(jsonPath("$.clientId").exists())
                .andExpect(jsonPath("$.restaurantId").exists())
                .andExpect(jsonPath("$.newStatus").exists());

        verifyNoInteractions(traceHandler);
    }

    @Test
    void registerTraceWithANonPositiveOrderIdReturns400() throws Exception {
        String json = """
                {"orderId": 0, "clientId": 21, "restaurantId": 1, "newStatus": "PENDING"}
                """;

        mockMvc.perform(post(TRACES_URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.orderId").exists());

        verifyNoInteractions(traceHandler);
    }

    @Test
    void registerTraceWithAnUnknownStatusReturns400WithAShortMessage() throws Exception {
        String json = """
                {"orderId": 7, "clientId": 21, "restaurantId": 1, "newStatus": "SHIPPED"}
                """;

        mockMvc.perform(post(TRACES_URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed or invalid JSON request"));

        verifyNoInteractions(traceHandler);
    }

    @Test
    void registerTraceWithABrokenJsonReturns400() throws Exception {
        mockMvc.perform(post(TRACES_URL).contentType(MediaType.APPLICATION_JSON).content("{\"orderId\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed or invalid JSON request"));

        verifyNoInteractions(traceHandler);
    }

    @Test
    void registerTraceWhenTheStatusChangeIsInvalidReturns400WithTheMessageOfTheDomain() throws Exception {
        doThrow(new InvalidTraceException("The first trace of an order must be PENDING"))
                .when(traceHandler).registerTrace(any(TraceRequestDto.class));

        mockMvc.perform(post(TRACES_URL).contentType(MediaType.APPLICATION_JSON).content(VALID_TRACE_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("The first trace of an order must be PENDING"));
    }

    @Test
    void findOrderTracesReturns200WithTheHistoryAndNoDataOfOtherPeople() throws Exception {
        TraceResponseDto pending = new TraceResponseDto(ORDER_ID, null, OrderStatus.PENDING, null, null, null);
        TraceResponseDto inPreparation = new TraceResponseDto(ORDER_ID, OrderStatus.PENDING,
                OrderStatus.IN_PREPARATION, null, 60L, 24L);
        when(traceHandler.findOrderTraces(ORDER_ID, CLIENT_ID)).thenReturn(List.of(pending, inPreparation));

        mockMvc.perform(get(ORDER_TRACES_URL).principal(clientAuthentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].newStatus").value("PENDING"))
                .andExpect(jsonPath("$[1].newStatus").value("IN_PREPARATION"))
                .andExpect(jsonPath("$[1].secondsInPreviousStatus").value(60))
                .andExpect(jsonPath("$[1].employeeId").value(24))
                .andExpect(jsonPath("$[0].clientId").doesNotExist())
                .andExpect(jsonPath("$[0].restaurantId").doesNotExist());
    }

    @Test
    void findOrderTracesWhenTheOrderHasNoTracesForTheClientReturns404() throws Exception {
        when(traceHandler.findOrderTraces(ORDER_ID, CLIENT_ID))
                .thenThrow(new TraceNotFoundException("The requested order has no traces"));

        mockMvc.perform(get(ORDER_TRACES_URL).principal(clientAuthentication))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("The requested order has no traces"));
    }

    @Test
    void findOrderTracesWithANonNumericIdReturns400WithAShortMessage() throws Exception {
        mockMvc.perform(get(TRACES_URL + "/orders/abc").principal(clientAuthentication))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'orderId'"));

        verifyNoInteractions(traceHandler);
    }
}
