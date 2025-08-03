package com.example.meeting.reservation.application;

import com.example.meeting.common.exception.ReservationNotFoundException;
import com.example.meeting.reservation.domain.entity.Reservation;
import com.example.meeting.reservation.infra.ReservationRepository;
import com.example.meeting.reservation.ui.dto.ReservationQueryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationQueryService {
    private final ReservationRepository reservationRepository;

    // 단건 조회 - N+1 문제 해결
    public ReservationQueryResponse getReservation(String reserveId) {
        Reservation reservation = reservationRepository.findByIdWithDetails(reserveId)
                .orElseThrow(() -> new ReservationNotFoundException(reserveId));
        return ReservationQueryResponse.from(reservation);
    }
}
