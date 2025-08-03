package com.example.meeting.reservation.ui.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReservationUpdateRequest {
    private String reserveId;
    private String startTime;  // "yyyyMMddHHmm" 형식
    private String endTime;    // "yyyyMMddHHmm" 형식
    private Integer numberOfPeople;
} 