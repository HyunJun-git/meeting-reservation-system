package com.example.meeting.payment.ui.controller;

import com.example.meeting.common.dto.ApiResponse;
import com.example.meeting.payment.application.service.PaymentIntegrationService;
import com.example.meeting.payment.domain.enums.PaymentProviderType;
import com.example.meeting.payment.domain.result.PaymentResult;
import com.example.meeting.payment.domain.enums.PaymentStatus;
import com.example.meeting.payment.ui.dto.request.WebhookRequest;
import com.example.meeting.payment.ui.dto.response.WebhookResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/webhooks/payments")
@Tag(name = "Webhook", description = "결제사 웹훅 수신 API")
@Slf4j
public class WebhookController {

    private final PaymentIntegrationService paymentIntegrationService;

    // A사 결제사 웹훅
    @PostMapping("/card-payment")
    public ResponseEntity<ApiResponse<WebhookResponse>> handleCardPaymentWebhook(@RequestBody WebhookRequest request) {
        try {
            log.info("A사 결제사 웹훅 수신: {}", request);
            
            // 실제로는 A사 웹훅 검증 로직 추가
            PaymentResult result = paymentIntegrationService.getPaymentStatus(request.getPaymentId());
            
            // 웹훅 결과에 따른 상태 업데이트
            paymentIntegrationService.processWebhook(request.getPaymentId(), result.getStatus());
            
            WebhookResponse response = WebhookResponse.success("A사 결제사 웹훅 처리 완료");
            return ResponseEntity.ok(ApiResponse.success(response, "A사 결제사 웹훅이 성공적으로 처리되었습니다."));
        } catch (Exception e) {
            throw e;
        }
    }

    // B사 결제사 웹훅
    @PostMapping("/simple-payment")
    public ResponseEntity<ApiResponse<WebhookResponse>> handleSimplePaymentWebhook(@RequestBody WebhookRequest request) {
        try {
            log.info("B사 결제사 웹훅 수신: {}", request);
            
            // 실제로는 B사 웹훅 검증 로직 추가
            PaymentResult result = paymentIntegrationService.getPaymentStatus(request.getPaymentId());
            
            // 웹훅 결과에 따른 상태 업데이트
            paymentIntegrationService.processWebhook(request.getPaymentId(), result.getStatus());
            
            WebhookResponse response = WebhookResponse.success("B사 결제사 웹훅 처리 완료");
            return ResponseEntity.ok(ApiResponse.success(response, "B사 결제사 웹훅이 성공적으로 처리되었습니다."));
        } catch (Exception e) {
            throw e;
        }
    }

    // C사 결제사 웹훅
    @PostMapping("/virtual-account")
    public ResponseEntity<ApiResponse<WebhookResponse>> handleVirtualAccountWebhook(@RequestBody WebhookRequest request) {
        try {
            log.info("C사 결제사 웹훅 수신: {}", request);
            
            // 실제로는 C사 웹훅 검증 로직 추가
            PaymentResult result = paymentIntegrationService.getPaymentStatus(request.getPaymentId());
            
            // 웹훅 결과에 따른 상태 업데이트
            paymentIntegrationService.processWebhook(request.getPaymentId(), result.getStatus());
            
            WebhookResponse response = WebhookResponse.success("C사 결제사 웹훅 처리 완료");
            return ResponseEntity.ok(ApiResponse.success(response, "C사 결제사 웹훅이 성공적으로 처리되었습니다."));
        } catch (Exception e) {
            throw e;
        }
    }
} 