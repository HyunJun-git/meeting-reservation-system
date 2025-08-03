package com.example.meeting.payment.domain.command;

import com.example.meeting.payment.domain.enums.PaymentProviderType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CreatePaymentCommand {
    private String reservationId;
    private int amount;
    private PaymentProviderType providerType;
    private String paymentMethod;
    private String userId;
} 