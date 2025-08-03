package com.example.meeting.reservation.ui.dto;

import com.example.meeting.common.constants.DateTimeConstants;
import com.example.meeting.reservation.domain.entity.Reservation;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ReservationQueryResponse {

    private String reserveId;
    private Long roomId;
    private String userId;
    private int numberOfPeople;
    private String startTime; // 포맷된 String
    private String endTime;
    private float cost;
    private String reservationStatus;

    public static ReservationQueryResponse from(Reservation reservation) {
        return new ReservationQueryResponse(
                reservation.getReserveId(),
                reservation.getMeetingRoom().getRoomId(),
                reservation.getUser().getUserId(),
                reservation.getNumberOfPeople(),
                reservation.getStartTime().format(DateTimeConstants.RESERVATION_FORMATTER),
                reservation.getEndTime().format(DateTimeConstants.RESERVATION_FORMATTER),
                reservation.getCost(),
                reservation.getReservationStatus().name()
        );
    }
}
