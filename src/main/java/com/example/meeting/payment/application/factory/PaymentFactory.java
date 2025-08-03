package com.example.meeting.payment.application.factory;

import com.example.meeting.payment.domain.enums.PaymentProviderType;
import com.example.meeting.payment.domain.service.PaymentService;
import com.example.meeting.payment.infra.external.CardPaymentService;
import com.example.meeting.payment.infra.external.SimplePaymentService;
import com.example.meeting.payment.infra.external.VirtualAccountPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentFactory {
    
    private final CardPaymentService cardPaymentService;
    private final SimplePaymentService simplePaymentService;
    private final VirtualAccountPaymentService virtualAccountPaymentService;
    
    public PaymentService getPaymentService(PaymentProviderType providerType) {
        return switch (providerType) {
            case CARD_PAYMENT -> cardPaymentService;
            case SIMPLE_PAYMENT -> simplePaymentService;
            case VIRTUAL_ACCOUNT -> virtualAccountPaymentService;
            default -> throw new IllegalArgumentException("지원하지 않는 결제사 타입입니다: " + providerType);
        };
    }
} 