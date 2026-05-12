package com.innowise.payment.controller;

import com.innowise.payment.dto.CreatePaymentRequest;
import com.innowise.payment.dto.PaymentDto;
import com.innowise.payment.entity.PaymentStatus;
import com.innowise.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Creates a new payment for the given order.
     * Payment status is determined by an external random number API.
     * Publishes a CREATE_PAYMENT event to Kafka after successful creation.
     */
    @PostMapping
    public PaymentDto createPayment(@Valid @RequestBody CreatePaymentRequest request) {
        return paymentService.createPayment(request);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal")
    public List<PaymentDto> getByUserId(@PathVariable Long userId) {
        return paymentService.getByUserId(userId);
    }

    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<PaymentDto> getByOrderId(@PathVariable Long orderId) {
        return paymentService.getByOrderId(orderId);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<PaymentDto> getByStatus(@PathVariable PaymentStatus status) {
        return paymentService.getByStatus(status);
    }

    @GetMapping("/user/{userId}/total")
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal")
    public BigDecimal getUserTotal(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return paymentService.getUserPaymentsTotal(userId, from, to);
    }

    @GetMapping("/total")
    @PreAuthorize("hasRole('ADMIN')")
    public BigDecimal getAllTotal(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return paymentService.getAllPaymentsTotal(from, to);
    }
}
