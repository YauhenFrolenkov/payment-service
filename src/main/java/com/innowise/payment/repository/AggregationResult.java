package com.innowise.payment.repository;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AggregationResult {
    private BigDecimal total;
}
