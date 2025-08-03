package com.example.meeting.payment.domain.service;

import com.example.meeting.payment.domain.enums.PaymentProviderType;

public interface PaymentProvider {
    PaymentProviderType getProviderType();
    String getProviderName();
    boolean supports(String paymentMethod);
} 