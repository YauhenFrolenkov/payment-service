package com.innowise.payment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.innowise.payment.dto.CreatePaymentRequest;
import com.innowise.payment.dto.PaymentDto;
import com.innowise.payment.entity.PaymentStatus;
import com.innowise.payment.security.CustomAccessDeniedHandler;
import com.innowise.payment.security.CustomAuthenticationEntryPoint;
import com.innowise.payment.security.JwtAuthenticationFilter;
import com.innowise.payment.security.SecurityConfig;
import com.innowise.payment.service.PaymentService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(PaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(SecurityConfig.class)
class PaymentControllerTest {


    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentService paymentService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomAuthenticationEntryPoint authenticationEntryPoint;

    @MockitoBean
    private CustomAccessDeniedHandler accessDeniedHandler;

    @Autowired
    private ObjectMapper objectMapper;

    private PaymentDto paymentDto;

    @BeforeEach
    void setUp() {
        paymentDto = new PaymentDto();
        paymentDto.setId("1");
        paymentDto.setUserId(10L);
        paymentDto.setOrderId(1L);
        paymentDto.setPaymentAmount(new BigDecimal("100.00"));
    }

    @Test
    @WithMockUser
    void createPayment_shouldReturnOk() throws Exception {

        CreatePaymentRequest request = new CreatePaymentRequest();
        request.setOrderId(1L);
        request.setUserId(10L);
        request.setPaymentAmount(new BigDecimal("100.00"));

        when(paymentService.createPayment(any())).thenReturn(paymentDto);

        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(paymentService).createPayment(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getByUserId_asAdmin_shouldReturnOk() throws Exception {

        when(paymentService.getByUserId(10L)).thenReturn(List.of(paymentDto));

        mockMvc.perform(get("/payments/user/10"))
                .andExpect(status().isOk());

        verify(paymentService).getByUserId(10L);
    }

    @Test
    void getByUserId_asOwner_shouldReturnOk() throws Exception {

        Authentication auth = new UsernamePasswordAuthenticationToken(
                10L,
                null,
                List.of()
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        when(paymentService.getByUserId(10L)).thenReturn(List.of(paymentDto));

        mockMvc.perform(get("/payments/user/10"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getByOrderId_shouldReturnOk() throws Exception {

        when(paymentService.getByOrderId(1L)).thenReturn(List.of(paymentDto));

        mockMvc.perform(get("/payments/order/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getByStatus_shouldReturnOk() throws Exception {

        when(paymentService.getByStatus(PaymentStatus.SUCCESS))
                .thenReturn(List.of(paymentDto));

        mockMvc.perform(get("/payments/status/SUCCESS"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUserTotal_shouldReturnOk() throws Exception {

        when(paymentService.getUserPaymentsTotal(any(), any(), any()))
                .thenReturn(new BigDecimal("100.00"));

        mockMvc.perform(get("/payments/user/10/total")
                        .param("from", "2024-01-01T00:00:00")
                        .param("to", "2024-12-31T00:00:00"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllTotal_shouldReturnOk() throws Exception {

        when(paymentService.getAllPaymentsTotal(any(), any()))
                .thenReturn(new BigDecimal("500.00"));

        mockMvc.perform(get("/payments/total")
                        .param("from", "2024-01-01T00:00:00")
                        .param("to", "2024-12-31T00:00:00"))
                .andExpect(status().isOk());
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }
}
