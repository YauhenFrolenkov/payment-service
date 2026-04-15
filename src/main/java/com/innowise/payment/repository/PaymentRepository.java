package com.innowise.payment.repository;

import com.innowise.payment.entity.Payment;
import com.innowise.payment.entity.PaymentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Aggregation;

import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepository extends MongoRepository<Payment, String> {

    List<Payment> findByUserId(Long userId);

    List<Payment> findByOrderId(Long orderId);

    List<Payment> findByStatus(PaymentStatus status);

    @Aggregation(pipeline = {
            "{ $match: { userId: ?0, timestamp: { $gte: ?1, $lte: ?2 } } }",
            "{ $group: { _id: null, total: { $sum: '$paymentAmount' } } }"
    })
    List<AggregationResult> getTotalByUserAndDateRange(Long userId,
                                                       LocalDateTime from,
                                                       LocalDateTime to);

    @Aggregation(pipeline = {
            "{ $match: { timestamp: { $gte: ?0, $lte: ?1 } } }",
            "{ $group: { _id: null, total: { $sum: '$paymentAmount' } } }"
    })
    List<AggregationResult> getTotalForAllUsers(LocalDateTime from,
                                                LocalDateTime to);
}
