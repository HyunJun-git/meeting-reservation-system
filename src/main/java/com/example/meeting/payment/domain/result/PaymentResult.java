package com.example.meeting.payment.domain.result;

import com.example.meeting.payment.domain.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class PaymentResult {
    private String paymentId;
    private PaymentStatus status;
    private String providerName;
    private String externalPaymentId;
    private int amount;
    private String errorMessage;
    private LocalDateTime processedAt;

    public static PaymentResult success(String paymentId, String providerName, 
                                      String externalPaymentId, int amount) {
        return new PaymentResult(paymentId, PaymentStatus.SUCCESS, providerName, 
                               externalPaymentId, amount, null, LocalDateTime.now());
    }

    public static PaymentResult failed(String paymentId, String providerName, 
                                     String errorMessage) {
        return new PaymentResult(paymentId, PaymentStatus.FAILED, providerName, 
                               null, 0, errorMessage, LocalDateTime.now());
    }

    public static PaymentResult pending(String paymentId, String providerName) {
        return new PaymentResult(paymentId, PaymentStatus.PENDING, providerName, 
                               null, 0, null, LocalDateTime.now());
    }
} 