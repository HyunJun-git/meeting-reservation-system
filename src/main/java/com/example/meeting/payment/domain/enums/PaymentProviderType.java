package com.example.meeting.payment.domain.enums;

public enum PaymentProviderType {
    CARD_PAYMENT("카드 결제"),
    SIMPLE_PAYMENT("간편 결제"),
    VIRTUAL_ACCOUNT("가상계좌");

    private final String description;

    PaymentProviderType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
} 