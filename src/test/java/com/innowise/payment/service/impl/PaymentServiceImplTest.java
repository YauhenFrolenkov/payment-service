package com.innowise.payment.service.impl;

import com.innowise.payment.client.RandomOrgClient;
import com.innowise.payment.dto.CreatePaymentRequest;
import com.innowise.payment.dto.PaymentDto;
import com.innowise.payment.entity.Payment;
import com.innowise.payment.entity.PaymentStatus;
import com.innowise.payment.kafka.producer.PaymentKafkaProducer;
import com.innowise.payment.mapper.PaymentMapper;
import com.innowise.payment.repository.AggregationResult;
import com.innowise.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {
    @Mock
    private PaymentRepository repository;

    @Mock
    private PaymentMapper mapper;

    @Mock
    private RandomOrgClient randomOrgClient;

    @Mock
    private PaymentKafkaProducer paymentKafkaProducer;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Payment payment;
    private PaymentDto paymentDto;
    private CreatePaymentRequest request;

    @BeforeEach
    void setUp() {
        request = new CreatePaymentRequest();
        request.setOrderId(1L);
        request.setUserId(10L);
        request.setPaymentAmount(new BigDecimal("100.00"));

        payment = new Payment();
        payment.setId("1");
        payment.setOrderId(1L);
        payment.setUserId(10L);
        payment.setPaymentAmount(new BigDecimal("100.00"));

        paymentDto = new PaymentDto();
        paymentDto.setId("1");
        paymentDto.setOrderId(1L);
        paymentDto.setUserId(10L);
        paymentDto.setPaymentAmount(new BigDecimal("100.00"));
    }

    @Test
    void createPayment_shouldReturnSuccess() {
        when(randomOrgClient.getRandomNumber()).thenReturn(2);
        when(mapper.toEntity(any())).thenReturn(payment);
        when(repository.save(any())).thenReturn(payment);
        when(mapper.toDto(any())).thenReturn(paymentDto);

        PaymentDto result = paymentService.createPayment(request);

        assertNotNull(result);
        verify(repository).save(any());
        verify(paymentKafkaProducer).sendCreatePaymentEvent(any());
    }

    @Test
    void createPayment_shouldReturnFailed() {
        when(randomOrgClient.getRandomNumber()).thenReturn(3);
        when(mapper.toEntity(any())).thenReturn(payment);
        when(repository.save(any())).thenReturn(payment);
        when(mapper.toDto(any())).thenReturn(paymentDto);

        PaymentDto result = paymentService.createPayment(request);

        assertNotNull(result);
        verify(repository).save(any());
        verify(paymentKafkaProducer).sendCreatePaymentEvent(any());
    }

    @Test
    void getByUserId_shouldReturnList() {
        when(repository.findByUserId(10L)).thenReturn(List.of(payment));
        when(mapper.toDto(any())).thenReturn(paymentDto);

        List<PaymentDto> result = paymentService.getByUserId(10L);

        assertEquals(1, result.size());
    }

    @Test
    void getByOrderId_shouldReturnList() {
        when(repository.findByOrderId(1L)).thenReturn(List.of(payment));
        when(mapper.toDto(any())).thenReturn(paymentDto);

        List<PaymentDto> result = paymentService.getByOrderId(1L);

        assertEquals(1, result.size());
    }

    @Test
    void getByStatus_shouldReturnList() {
        when(repository.findByStatus(PaymentStatus.SUCCESS)).thenReturn(List.of(payment));
        when(mapper.toDto(any())).thenReturn(paymentDto);

        List<PaymentDto> result = paymentService.getByStatus(PaymentStatus.SUCCESS);

        assertEquals(1, result.size());
    }

    @Test
    void getUserPaymentsTotal_shouldReturnValue() {
        AggregationResult aggregationResult = new AggregationResult();
        aggregationResult.setTotal(new BigDecimal("150.00"));

        when(repository.getTotalByUserAndDateRange(any(), any(), any()))
                .thenReturn(List.of(aggregationResult));

        BigDecimal result = paymentService.getUserPaymentsTotal(10L, LocalDateTime.now(), LocalDateTime.now());

        assertEquals(new BigDecimal("150.00"), result);
    }

    @Test
    void getUserPaymentsTotal_shouldReturnZero_whenEmpty() {
        when(repository.getTotalByUserAndDateRange(any(), any(), any()))
                .thenReturn(List.of());

        BigDecimal result = paymentService.getUserPaymentsTotal(10L, LocalDateTime.now(), LocalDateTime.now());

        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void getAllPaymentsTotal_shouldReturnValue() {
        AggregationResult aggregationResult = new AggregationResult();
        aggregationResult.setTotal(new BigDecimal("300.00"));

        when(repository.getTotalForAllUsers(any(), any()))
                .thenReturn(List.of(aggregationResult));

        BigDecimal result = paymentService.getAllPaymentsTotal(LocalDateTime.now(), LocalDateTime.now());

        assertEquals(new BigDecimal("300.00"), result);
    }

    @Test
    void getAllPaymentsTotal_shouldReturnZero_whenEmpty() {
        when(repository.getTotalForAllUsers(any(), any()))
                .thenReturn(List.of());

        BigDecimal result = paymentService.getAllPaymentsTotal(LocalDateTime.now(), LocalDateTime.now());

        assertEquals(BigDecimal.ZERO, result);
    }

}
