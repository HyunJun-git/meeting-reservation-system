package com.example.meeting.meetingroom.domain;

import com.example.meeting.meetingroom.domain.entity.MeetingRoom;
import com.example.meeting.meetingroom.infra.MeetingRoomRepository;
import com.example.meeting.reservation.infra.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Service
public class MeetingRoomService {
    private final MeetingRoomRepository meetingRoomRepository;
    private final ReservationRepository reservationRepository;

    public List<MeetingRoom> findAll() {
        return meetingRoomRepository.findAll();
    }

    /**
     * 회의실의 현재 사용 가능 상태를 확인하는 도메인 로직
     */
    public boolean isCurrentlyAvailable(Long roomId) {
        LocalDateTime now = LocalDateTime.now();
        return !reservationRepository
                .existsByRoomIdAndTimeRange(
                        roomId, now, now
                );
    }

    /**
     * 특정 시간대에 회의실이 사용 가능한지 확인하는 도메인 로직
     */
    public boolean isAvailableAtTime(Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        return !reservationRepository
                .existsByRoomIdAndTimeRange(
                        roomId, startTime, endTime
                );
    }
}

