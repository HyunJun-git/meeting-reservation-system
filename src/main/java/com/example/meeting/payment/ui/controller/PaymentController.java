package com.example.meeting.payment.ui.controller;

import com.example.meeting.common.dto.ApiResponse;
import com.example.meeting.payment.application.service.PaymentIntegrationService;
import com.example.meeting.payment.domain.entity.Payment;
import com.example.meeting.payment.domain.enums.PaymentProviderType;
import com.example.meeting.payment.domain.result.PaymentResult;
import com.example.meeting.payment.infra.repository.PaymentRepository;
import com.example.meeting.payment.ui.dto.request.PaymentRequest;
import com.example.meeting.payment.ui.dto.response.PaymentResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payments")
@Tag(name = "Payment", description = "결제 관련 API")
public class PaymentController {

    private final PaymentIntegrationService paymentIntegrationService;
    private final PaymentRepository paymentRepository;

    // 결제 처리
    @PostMapping("/{reservationId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(@PathVariable String reservationId, @RequestBody PaymentRequest request) {
        try {
            PaymentResult result = paymentIntegrationService.processPayment(
                    reservationId,
                    request.getProviderType(),
                    request.getPaymentMethod(),
                    request.getUserId()
            );
            
            PaymentResponse response = PaymentResponse.from(result);
            return ResponseEntity.ok(ApiResponse.success(response, "결제가 성공적으로 처리되었습니다."));
        } catch (Exception e) {
            throw e;
        }
    }

    // 결제 상태 조회
    @GetMapping("/{paymentId}/status")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentStatus(@PathVariable String paymentId) {
        try {
            // Payment 엔티티에서 조회하여 userId 포함
            Payment payment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new IllegalArgumentException("결제 정보를 찾을 수 없습니다."));
            
            PaymentResponse response = PaymentResponse.from(payment);
            return ResponseEntity.ok(ApiResponse.success(response, "결제 상태를 성공적으로 조회했습니다."));
        } catch (Exception e) {
            throw e;
        }
    }
} 