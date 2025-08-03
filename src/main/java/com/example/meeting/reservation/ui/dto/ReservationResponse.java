package com.example.meeting.reservation.ui.dto;

import com.example.meeting.reservation.domain.entity.Reservation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@Schema(description = "예약 응답")
public class ReservationResponse {
    @Schema(description = "예약 ID", example = "res_202412011400_user123")
    private String reserveId;
    
    @Schema(description = "회의실 ID", example = "1")
    private Long roomId;
    
    @Schema(description = "사용자 ID", example = "user123")
    private String userId;
    
    @Schema(description = "예약 인원 수", example = "5")
    private int numberOfPeople;
    
    @Schema(description = "예약 상태", example = "PENDING")
    private String reservationStatus;
    
    @Schema(description = "예약 비용", example = "30000.0")
    private float cost;
    
    @Schema(description = "응답 메시지", example = "예약이 성공적으로 생성되었습니다.")
    private String message;

    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getReserveId(),
                reservation.getMeetingRoom().getRoomId(),
                reservation.getUser().getUserId(),
                reservation.getNumberOfPeople(),
                reservation.getReservationStatus().name(),
                reservation.getCost(),
                "예약이 성공적으로 생성되었습니다."
        );
    }
}