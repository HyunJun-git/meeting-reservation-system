package com.example.meeting.common.exception;

public class ReservationNotFoundException extends RuntimeException {
    
    public ReservationNotFoundException(String reserveId) {
        super("예약을 찾을 수 없습니다. reserveId: " + reserveId);
    }
    
    public ReservationNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
} 