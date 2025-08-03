package com.example.meeting.payment.ui.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "웹훅 요청")
public class WebhookRequest {
    
    @Schema(description = "결제 ID", example = "CARD_12345678")
    private String paymentId;
    
    @Schema(description = "결제 상태", example = "SUCCESS")
    private String status;
    
    @Schema(description = "결제 금액", example = "10000")
    private int amount;
    
    @Schema(description = "오류 메시지", example = "카드 한도 초과")
    private String errorMessage;
} 