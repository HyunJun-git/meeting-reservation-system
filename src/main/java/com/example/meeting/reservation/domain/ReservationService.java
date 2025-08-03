package com.example.meeting.reservation.domain;

import com.example.meeting.meetingroom.domain.entity.MeetingRoom;
import com.example.meeting.reservation.domain.command.CreateReservationCommand;
import com.example.meeting.reservation.infra.ReservationRepository;
import com.example.meeting.user.domain.entity.User;
import com.example.meeting.user.infra.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.meeting.reservation.domain.entity.Reservation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    public Reservation createReservation(MeetingRoom meetingRoom, CreateReservationCommand command) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
        LocalDateTime startTime = LocalDateTime.parse(command.getStartTime(), formatter);
        LocalDateTime endTime = LocalDateTime.parse(command.getEndTime(), formatter);

        // User 조회
        User user = userRepository.findById(command.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        float cost = meetingRoom.calculateCost(startTime, endTime);

        return Reservation.create(
                meetingRoom,
                user,
                command.getNumberOfPeople(),
                startTime,
                endTime,
                cost
        );
    }

    /**
     * 예약 가능 여부를 확인하는 도메인 로직
     * PENDING, CONFIRMED 상태의 예약이 해당 시간대에 없으면 예약 가능
     */
    public boolean isReservationAvailable(Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        List<ReservationStatus> activeStatuses = Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);
        List<Reservation> existingReservations = reservationRepository
                .findConflictingReservations(roomId, activeStatuses, startTime, endTime);
        
        return existingReservations.isEmpty();
    }

    /**
     * 예약 수정 시 기존 예약을 제외하고 겹침을 확인하는 도메인 로직
     */
    public boolean isReservationAvailableExcluding(Long roomId, LocalDateTime startTime, LocalDateTime endTime, String excludeReserveId) {
        List<ReservationStatus> activeStatuses = Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);
        List<Reservation> existingReservations = reservationRepository
                .findConflictingReservationsExcluding(roomId, activeStatuses, startTime, endTime, excludeReserveId);
        
        return existingReservations.isEmpty();
    }
}