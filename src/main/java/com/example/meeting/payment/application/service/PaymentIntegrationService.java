package com.example.meeting.payment.application.service;

import com.example.meeting.common.constants.LockConstants;
import com.example.meeting.common.distributedlock.DistributedLockService;
import com.example.meeting.payment.application.factory.PaymentFactory;
import com.example.meeting.payment.domain.command.CreatePaymentCommand;
import com.example.meeting.payment.domain.entity.Payment;
import com.example.meeting.payment.domain.enums.PaymentProviderType;
import com.example.meeting.payment.domain.enums.PaymentStatus;
import com.example.meeting.payment.domain.result.PaymentResult;
import com.example.meeting.payment.domain.service.PaymentService;
import com.example.meeting.payment.infra.repository.PaymentRepository;
import com.example.meeting.reservation.domain.ReservationStatus;
import com.example.meeting.reservation.domain.entity.Reservation;
import com.example.meeting.reservation.infra.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentIntegrationService {
    
    private final PaymentFactory paymentFactory;
    private final ReservationRepository reservationRepository;
    private final PaymentRepository paymentRepository;
    private final DistributedLockService distributedLockService;

    @Transactional
    public PaymentResult processPayment(String reservationId, PaymentProviderType providerType, 
                                     String paymentMethod, String userId) {
        
        // 분산락을 사용하여 동시성 제어 - 최적화된 시간 사용
        return distributedLockService.executeWithLock(
            "payment:" + reservationId,
            LockConstants.PAYMENT_LOCK_TIMEOUT, LockConstants.PAYMENT_WAIT_TIMEOUT,
            () -> {
                // 예약 정보 조회
                Reservation reservation = reservationRepository.findById(reservationId)
                        .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다."));

                // 예약 상태 검증
                if (reservation.getReservationStatus() == ReservationStatus.CANCELLED) {
                    throw new IllegalStateException("취소된 예약은 결제할 수 없습니다.");
                }
                
                if (reservation.getReservationStatus() == ReservationStatus.CONFIRMED) {
                    throw new IllegalStateException("이미 결제가 완료된 예약입니다.");
                }

                // 사용자 ID 검증
                if (!reservation.getUser().getUserId().equals(userId)) {
                    throw new IllegalArgumentException("예약한 사용자와 결제 요청 사용자가 일치하지 않습니다. 예약자: " + 
                            reservation.getUser().getUserId() + ", 결제 요청자: " + userId);
                }

                // 결제 요청 생성
                CreatePaymentCommand command = new CreatePaymentCommand(
                        reservationId,
                        (int) reservation.getCost(),
                        providerType,
                        paymentMethod,
                        userId
                );

                // 해당 결제사 서비스 선택
                PaymentService paymentService = paymentFactory.getPaymentService(providerType);
                
                // 결제 처리
                PaymentResult result = paymentService.processPayment(command);
                
                // Payment 엔티티 생성 및 저장
                Payment payment = Payment.create(
                        result.getExternalPaymentId(),
                        reservation,
                        (int) reservation.getCost(),
                        paymentMethod
                );
                
                paymentRepository.save(payment);
                
                // 결제 결과에 따른 즉시 처리
                if (result.getStatus() == PaymentStatus.SUCCESS) {
                    payment.complete();
                    reservation.confirmPayment(result.getExternalPaymentId());
                    log.info("결제 성공 - 예약 확정: {}", reservationId);
                } else if (result.getStatus() == PaymentStatus.FAILED) {
                    payment.fail();
                    reservation.cancel();
                    log.error("결제 실패 - 예약 취소: {}", reservationId);
                }
                
                // DB 저장
                paymentRepository.save(payment);
                reservationRepository.save(reservation);
                return result;
            }
        );
    }

    public PaymentResult getPaymentStatus(String paymentId) {
        PaymentProviderType providerType = extractProviderType(paymentId);
        PaymentService paymentService = paymentFactory.getPaymentService(providerType);
        
        return paymentService.getPaymentStatus(paymentId);
    }

    @Transactional
    public void processWebhook(String paymentId, PaymentStatus status) {
        // 분산락을 사용하여 웹훅 처리 동시성 제어 - 최적화된 시간 사용
        distributedLockService.executeWithLock(
            "webhook:" + paymentId,
            LockConstants.WEBHOOK_LOCK_TIMEOUT,
            LockConstants.WEBHOOK_WAIT_TIMEOUT,
            () -> {
                // Payment 엔티티 조회
                Payment payment = paymentRepository.findById(paymentId)
                        .orElseThrow(() -> new IllegalArgumentException("결제 정보를 찾을 수 없습니다."));
                
                Reservation reservation = payment.getReservation();
                
                // 결제 상태에 따른 처리
                if (status == PaymentStatus.SUCCESS) {
                    payment.complete();
                    reservation.confirmPayment(paymentId);
                    log.info("웹훅 - 결제 성공, 예약 확정: {}", paymentId);
                } else if (status == PaymentStatus.FAILED) {
                    payment.fail();
                    reservation.cancel();
                    log.error("웹훅 - 결제 실패, 예약 취소: {}", paymentId);
                } else if (status == PaymentStatus.CANCELLED) {
                    payment.cancel();
                    reservation.cancel();
                    log.info("웹훅 - 결제 취소, 예약 취소: {}", paymentId);
                }
                
                // DB 저장
                paymentRepository.save(payment);
                reservationRepository.save(reservation);
                return null;
            }
        );
    }

    private PaymentProviderType extractProviderType(String paymentId) {
        if (paymentId.startsWith("CARD_")) {
            return PaymentProviderType.CARD_PAYMENT;
        } else if (paymentId.startsWith("SIMPLE_")) {
            return PaymentProviderType.SIMPLE_PAYMENT;
        } else if (paymentId.startsWith("VA_")) {
            return PaymentProviderType.VIRTUAL_ACCOUNT;
        } else {
            throw new IllegalArgumentException("알 수 없는 결제사 타입: " + paymentId);
        }
    }
} 