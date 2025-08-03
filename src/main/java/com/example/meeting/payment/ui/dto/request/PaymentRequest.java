package com.example.meeting.payment.ui.dto.request;

import com.example.meeting.payment.domain.enums.PaymentProviderType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "결제 요청")
public class PaymentRequest {
    
    @Schema(description = "결제사 타입", example = "CARD_PAYMENT")
    private PaymentProviderType providerType;
    
    @Schema(description = "결제 방법", example = "신용카드")
    private String paymentMethod;
    
    @Schema(description = "사용자 ID", example = "user123")
    private String userId;
} 