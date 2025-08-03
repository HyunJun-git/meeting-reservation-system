package com.example.meeting.payment.ui.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "웹훅 응답")
public class WebhookResponse {
    
    @Schema(description = "응답 메시지", example = "웹훅 처리 완료")
    private String message;
    
    @Schema(description = "처리 성공 여부", example = "true")
    private boolean success;
    
    public static WebhookResponse success(String message) {
        return new WebhookResponse(message, true);
    }
    
    public static WebhookResponse failure(String message) {
        return new WebhookResponse(message, false);
    }
} 