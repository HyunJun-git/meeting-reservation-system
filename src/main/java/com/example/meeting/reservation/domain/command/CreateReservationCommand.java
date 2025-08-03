package com.example.meeting.reservation.domain.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CreateReservationCommand {

    private final String userId;
    private final int numberOfPeople;
    private final String startTime;
    private final String endTime;
}
