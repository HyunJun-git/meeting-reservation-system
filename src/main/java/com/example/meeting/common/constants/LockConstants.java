package com.example.meeting.common.constants;

import java.time.Duration;

public class LockConstants {
    
    // 예약 관련 락 시간
    public static final Duration RESERVATION_LOCK_TIMEOUT = Duration.ofSeconds(5);
    public static final Duration RESERVATION_WAIT_TIMEOUT = Duration.ofSeconds(3);
    
    // 예약 취소 락 시간 (더 빠른 처리)
    public static final Duration RESERVATION_CANCEL_LOCK_TIMEOUT = Duration.ofSeconds(3);
    public static final Duration RESERVATION_CANCEL_WAIT_TIMEOUT = Duration.ofSeconds(2);
    
    // 결제 관련 락 시간
    public static final Duration PAYMENT_LOCK_TIMEOUT = Duration.ofSeconds(10);
    public static final Duration PAYMENT_WAIT_TIMEOUT = Duration.ofSeconds(5);
    
    // 웹훅 처리 락 시간
    public static final Duration WEBHOOK_LOCK_TIMEOUT = Duration.ofSeconds(5);
    public static final Duration WEBHOOK_WAIT_TIMEOUT = Duration.ofSeconds(3);
} 