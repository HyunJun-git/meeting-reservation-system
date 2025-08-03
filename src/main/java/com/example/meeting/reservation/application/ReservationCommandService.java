package com.example.meeting.reservation.application;

import com.example.meeting.common.constants.DateTimeConstants;
import com.example.meeting.common.constants.LockConstants;
import com.example.meeting.common.distributedlock.DistributedLockService;
import com.example.meeting.meetingroom.domain.entity.MeetingRoom;
import com.example.meeting.meetingroom.infra.MeetingRoomRepository;
import com.example.meeting.reservation.domain.ReservationService;
import com.example.meeting.reservation.domain.command.CreateReservationCommand;
import com.example.meeting.reservation.domain.entity.Reservation;
import com.example.meeting.reservation.infra.ReservationRepository;
import com.example.meeting.reservation.ui.dto.ReservationRequest;
import com.example.meeting.reservation.ui.dto.ReservationResponse;
import com.example.meeting.reservation.ui.dto.ReservationUpdateRequest;
import com.example.meeting.user.domain.entity.User;
import com.example.meeting.user.infra.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationCommandService {
    
    private final ReservationService reservationService;
    private final ReservationRepository reservationRepository;
    private final MeetingRoomRepository meetingRoomRepository;
    private final UserRepository userRepository;
    private final DistributedLockService distributedLockService;

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request) {
        // 회의실 단위 분산락 키 생성
        String roomLockKey = "reservation:room:" + request.getRoomId();
        
        // 분산락 실행 - 최적화된 시간 사용
        return distributedLockService.executeWithLock(
            roomLockKey,
            LockConstants.RESERVATION_LOCK_TIMEOUT, LockConstants.RESERVATION_WAIT_TIMEOUT,
            () -> {
                // 예약 시간 유효성 검증
                validateReservationTime(request);

                // 회의실 조회
                MeetingRoom meetingRoom = meetingRoomRepository.findById(request.getRoomId())
                        .orElseThrow(() -> new IllegalArgumentException("회의실을 찾을 수 없습니다."));
                
                // 사용자 조회
                User user = userRepository.findById(request.getUserId())
                        .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
                
                // 예약 가능 여부 확인
                if (!reservationService.isReservationAvailable(request.getRoomId(), 
                        parseDateTime(request.getStartTime()), parseDateTime(request.getEndTime()))) {
                    throw new IllegalStateException("해당 시간대에 이미 예약이 있습니다.");
                }
                
                // 예약 인원 수 검증
                if (request.getNumberOfPeople() > meetingRoom.getCapability()) {
                    throw new IllegalArgumentException("예약 인원 수(" + request.getNumberOfPeople() + 
                            "명)가 회의실 수용 인원(" + meetingRoom.getCapability() + "명)을 초과합니다.");
                }
                
                // 예약 생성
                CreateReservationCommand command = new CreateReservationCommand(
                        request.getUserId(),
                        request.getNumberOfPeople(),
                        request.getStartTime(),
                        request.getEndTime()
                );
                
                Reservation reservation = reservationService.createReservation(meetingRoom, command);
                reservationRepository.save(reservation); // 새로운 엔티티는 save() 필요
                
                log.info("예약 생성 완료: {}", reservation.getReserveId());
                return ReservationResponse.from(reservation);
            }
        );
    }

    @Transactional
    public ReservationResponse updateReservation(ReservationUpdateRequest request) {
        // 예약 조회
        Reservation reservation = reservationRepository.findById(request.getReserveId())
                .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다."));
        
        // 회의실 단위 분산락 키 생성
        String roomLockKey = "reservation:room:" + reservation.getMeetingRoom().getRoomId();
        
        // 분산락 실행 - 최적화된 시간 사용
        return distributedLockService.executeWithLock(
            roomLockKey,
            LockConstants.RESERVATION_LOCK_TIMEOUT, LockConstants.RESERVATION_WAIT_TIMEOUT,
            () -> {
                // 수정할 시간 파싱
                LocalDateTime newStartTime = parseDateTime(request.getStartTime());
                LocalDateTime newEndTime = parseDateTime(request.getEndTime());
                
                // 시간 유효성 검증
                validateTime(newStartTime, newEndTime);
                
                // 기존 예약 시간과 새로운 시간이 다른 경우에만 겹침 검사
                if (!reservation.getStartTime().equals(newStartTime) || !reservation.getEndTime().equals(newEndTime)) {
                    // 기존 예약을 제외하고 새로운 시간대에 예약 가능한지 확인
                    if (!reservationService.isReservationAvailableExcluding(
                            reservation.getMeetingRoom().getRoomId(), 
                            newStartTime, 
                            newEndTime, 
                            reservation.getReserveId())) {
                        throw new IllegalStateException("해당 시간대에 이미 예약이 있습니다.");
                    }
                }
                
                // 예약 수정
                reservation.update(newStartTime, newEndTime, request.getNumberOfPeople());
                // save() 제거 - JPA가 자동으로 처리
                
                log.info("예약 수정 완료: {}", reservation.getReserveId());
                return ReservationResponse.from(reservation);
            }
        );
    }

    @Transactional
    public void cancelReservation(String reserveId) {
        // 분산락을 사용하여 동시성 제어 - 최적화된 시간 사용
        distributedLockService.executeWithLock(
            "reservation:cancel:" + reserveId,
            LockConstants.RESERVATION_CANCEL_LOCK_TIMEOUT,
            LockConstants.RESERVATION_CANCEL_WAIT_TIMEOUT,
            () -> {
                Reservation reservation = reservationRepository.findById(reserveId)
                        .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다."));
                
                reservation.cancel();

                log.info("예약 취소 완료: {}", reserveId);
                return null;
            }
        );
    }

    /**
     * 시간 유효성 검증 (공통)
     */
    private void validateTime(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("시작 시간은 종료 시간보다 빨라야 합니다.");
        }
        
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("과거 시간으로는 예약할 수 없습니다.");
        }
        
        // 30분과 정각만 예약 가능하도록 검증
        validateTimeSlot(startTime);
        validateTimeSlot(endTime);
    }
    
    /**
     * 시간대 검증 (30분과 정각만 예약 가능)
     */
    private void validateTimeSlot(LocalDateTime dateTime) {
        int minute = dateTime.getMinute();
        if (minute != 0 && minute != 30) {
            throw new IllegalArgumentException("예약은 정각(00분)과 30분에만 가능합니다. 현재 시간: " + 
                    dateTime.format(DateTimeConstants.LOG_FORMATTER));
        }
    }

    private void validateReservationTime(ReservationRequest request) {
        LocalDateTime startTime = parseDateTime(request.getStartTime());
        LocalDateTime endTime = parseDateTime(request.getEndTime());
        validateTime(startTime, endTime);
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        LocalDateTime parsed = LocalDateTime.parse(dateTimeStr, DateTimeConstants.RESERVATION_FORMATTER);
        if (log.isDebugEnabled()) {
            log.debug("시간 파싱: {} -> {}", dateTimeStr, parsed);
        }
        return parsed;
    }
}
