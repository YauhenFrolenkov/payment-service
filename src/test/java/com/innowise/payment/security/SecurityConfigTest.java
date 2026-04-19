package com.innowise.payment.security;

import com.innowise.payment.controller.PaymentController;
import com.innowise.payment.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentService paymentService;

    @MockitoBean
    private JwtProvider jwtProvider;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomAuthenticationEntryPoint authenticationEntryPoint;

    @MockitoBean
    private CustomAccessDeniedHandler accessDeniedHandler;

    @Test
    void shouldReturnUnauthorized_whenNoAuth_onPaymentsEndpoint() throws Exception {
        mockMvc.perform(get("/payments/user/10"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnUnauthorized_whenNoAuth_onPaymentsTotalEndpoint() throws Exception {
        mockMvc.perform(get("/payments/total")
                        .param("from", "2024-01-01T00:00:00")
                        .param("to", "2024-12-31T00:00:00"))
                .andExpect(status().isUnauthorized());
    }
}
