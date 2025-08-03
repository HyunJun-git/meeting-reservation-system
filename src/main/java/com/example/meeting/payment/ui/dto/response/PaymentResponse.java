package com.example.meeting.payment.ui.dto.response;

import com.example.meeting.payment.domain.result.PaymentResult;
import com.example.meeting.payment.domain.enums.PaymentStatus;
import com.example.meeting.payment.domain.entity.Payment;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.format.DateTimeFormatter;

@Getter
@AllArgsConstructor
public class PaymentResponse {
    private String paymentId;
    private String status;
    private String providerName;
    private String externalPaymentId;
    private int amount;
    private String errorMessage;
    private String processedAt;
    private String userId; // 예약자 ID 추가

    public static PaymentResponse from(PaymentResult result) {
        return new PaymentResponse(
                result.getPaymentId(),
                result.getStatus().name(),
                result.getProviderName(),
                result.getExternalPaymentId(),
                result.getAmount(),
                result.getErrorMessage(),
                result.getProcessedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                null // PaymentResult에는 userId가 없으므로 null
        );
    }

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getPaymentId(),
                payment.getStatus(),
                "결제사", // 실제로는 Payment 엔티티에 provider 정보가 있어야 함
                payment.getPaymentId(), // externalPaymentId 대신 paymentId 사용
                payment.getAmount(),
                null, // errorMessage는 Payment 엔티티에 없음
                payment.getPaymentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                payment.getReservation().getUser().getUserId() // 예약자 ID
        );
    }
} 