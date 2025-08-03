package com.example.meeting.payment.domain.service;

import com.example.meeting.payment.domain.command.CreatePaymentCommand;
import com.example.meeting.payment.domain.result.PaymentResult;

public interface PaymentService {
    PaymentResult processPayment(CreatePaymentCommand command);
    PaymentResult getPaymentStatus(String paymentId);
}
