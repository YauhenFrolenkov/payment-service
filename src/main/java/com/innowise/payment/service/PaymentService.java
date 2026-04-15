package com.innowise.payment.service;

import com.innowise.payment.dto.CreatePaymentRequest;
import com.innowise.payment.dto.PaymentDto;
import com.innowise.payment.entity.PaymentStatus;

import java.util.List;

public interface PaymentService {

    PaymentDto createPayment(CreatePaymentRequest request);
    List<PaymentDto> getByUserId(Long userId);
    List<PaymentDto> getByOrderId(Long orderId);
    List<PaymentDto> getByStatus(PaymentStatus status);
}
