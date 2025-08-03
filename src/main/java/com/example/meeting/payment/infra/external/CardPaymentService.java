package com.example.meeting.payment.infra.external;

import com.example.meeting.payment.domain.command.CreatePaymentCommand;
import com.example.meeting.payment.domain.enums.PaymentStatus;
import com.example.meeting.payment.domain.result.PaymentResult;
import com.example.meeting.payment.domain.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class CardPaymentService implements PaymentService {

    @Override
    public PaymentResult processPayment(CreatePaymentCommand command) {
        log.info("A사 결제사 - 신용카드 결제 처리: {}", command.getReservationId());
        
        // 입력값 검증
        if (command.getAmount() <= 0) {
            throw new IllegalArgumentException("결제 금액은 0보다 커야 합니다.");
        }
        
        if (command.getReservationId() == null || command.getReservationId().trim().isEmpty()) {
            throw new IllegalArgumentException("예약 ID는 필수입니다.");
        }
        
        // 실제로는 A사 API 호출
        // 여기서는 Mock 구현
        try {
            // 결제 성공 시뮬레이션 (90% 성공률)
            if (Math.random() > 0.1) {
                String externalPaymentId = "CARD_" + UUID.randomUUID().toString().substring(0, 8);
                return PaymentResult.success(
                    command.getReservationId(),
                    "A사 결제사",
                    externalPaymentId,
                    command.getAmount()
                );
            } else {
                return PaymentResult.failed(
                    command.getReservationId(),
                    "A사 결제사",
                    "카드 한도 초과"
                );
            }
        } catch (Exception e) {
            log.error("A사 결제사 결제 처리 중 오류: {}", e.getMessage(), e);
            return PaymentResult.failed(
                command.getReservationId(),
                "A사 결제사",
                "결제 처리 중 오류 발생: " + e.getMessage()
            );
        }
    }

    @Override
    public PaymentResult getPaymentStatus(String paymentId) {
        log.info("A사 결제사 - 결제 상태 조회: {}", paymentId);
        
        if (paymentId == null || paymentId.trim().isEmpty()) {
            throw new IllegalArgumentException("결제 ID는 필수입니다.");
        }
        
        // 실제로는 A사 API 호출
        try {
            return PaymentResult.success(paymentId, "A사 결제사", "CARD_12345678", 10000);
        } catch (Exception e) {
            log.error("A사 결제사 상태 조회 중 오류: {}", e.getMessage(), e);
            throw new RuntimeException("결제 상태 조회 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
} 