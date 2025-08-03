package com.example.meeting.common.constants;

import java.time.format.DateTimeFormatter;

public class DateTimeConstants {
    
    // 예약 시간 포맷터
    public static final DateTimeFormatter RESERVATION_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyyMMddHHmm");
    
    // 로그용 시간 포맷터
    public static final DateTimeFormatter LOG_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
} 