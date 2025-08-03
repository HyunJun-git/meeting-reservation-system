package com.example.meeting.reservation.domain;

import com.example.meeting.meetingroom.domain.entity.MeetingRoom;
import com.example.meeting.reservation.domain.command.CreateReservationCommand;
import com.example.meeting.reservation.domain.entity.Reservation;
import com.example.meeting.reservation.infra.ReservationRepository;
import com.example.meeting.user.domain.entity.User;
import com.example.meeting.user.infra.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReservationService reservationService;

    private MeetingRoom meetingRoom;
    private User user;
    private CreateReservationCommand command;

    @BeforeEach
    void setUp() {
        meetingRoom = new MeetingRoom() {
            @Override
            public Long getRoomId() { return 1L; }
            @Override
            public String getRoomName() { return "회의실 A"; }
            @Override
            public int getCapability() { return 10; }
            @Override
            public int getCost() { return 10000; }
            @Override
            public float calculateCost(LocalDateTime startTime, LocalDateTime endTime) {
                return 10000.0f;
            }
        };

        user = new User("user123", "테스트 사용자");
        command = new CreateReservationCommand("user123", 5, "202412011400", "202412011500");
    }

    @Test
    @DisplayName("예약 생성 성공")
    void createReservation_Success() {
        // given
        when(userRepository.findById("user123")).thenReturn(Optional.of(user));

        // when
        Reservation reservation = reservationService.createReservation(meetingRoom, command);

        // then
        assertThat(reservation).isNotNull();
        assertThat(reservation.getMeetingRoom()).isEqualTo(meetingRoom);
        assertThat(reservation.getUser().getUserId()).isEqualTo("user123");
        assertThat(reservation.getNumberOfPeople()).isEqualTo(5);
        assertThat(reservation.getReservationStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(reservation.getCost()).isEqualTo(10000.0f);
    }

    @Test
    @DisplayName("예약 가능 여부 확인 - 예약 가능한 경우")
    void isReservationAvailable_Available() {
        // given
        LocalDateTime startTime = LocalDateTime.of(2024, 12, 1, 14, 0);
        LocalDateTime endTime = LocalDateTime.of(2024, 12, 1, 15, 0);
        when(reservationRepository.findConflictingReservations(
                any(), any(), any(), any())).thenReturn(List.of());

        // when
        boolean isAvailable = reservationService.isReservationAvailable(1L, startTime, endTime);

        // then
        assertThat(isAvailable).isTrue();
    }

    @Test
    @DisplayName("예약 가능 여부 확인 - 이미 예약된 경우")
    void isReservationAvailable_NotAvailable() {
        // given
        LocalDateTime startTime = LocalDateTime.of(2024, 12, 1, 14, 0);
        LocalDateTime endTime = LocalDateTime.of(2024, 12, 1, 15, 0);
        
        Reservation existingReservation = Reservation.create(meetingRoom, user, 3, startTime, endTime, 10000.0f);
        
        when(reservationRepository.findConflictingReservations(
                any(), any(), any(), any())).thenReturn(Arrays.asList(existingReservation));

        // when
        boolean isAvailable = reservationService.isReservationAvailable(1L, startTime, endTime);

        // then
        assertThat(isAvailable).isFalse();
    }

    @Test
    @DisplayName("예약 수정 시 기존 예약 제외하고 겹침 확인 - 겹치지 않는 경우")
    void isReservationAvailableExcluding_Available() {
        // given
        LocalDateTime startTime = LocalDateTime.of(2024, 12, 1, 14, 0);
        LocalDateTime endTime = LocalDateTime.of(2024, 12, 1, 15, 0);
        String excludeReserveId = "reserve123";
        
        when(reservationRepository.findConflictingReservationsExcluding(
                any(), any(), any(), any(), any())).thenReturn(List.of());

        // when
        boolean isAvailable = reservationService.isReservationAvailableExcluding(1L, startTime, endTime, excludeReserveId);

        // then
        assertThat(isAvailable).isTrue();
    }

    @Test
    @DisplayName("예약 수정 시 기존 예약 제외하고 겹침 확인 - 겹치는 경우")
    void isReservationAvailableExcluding_NotAvailable() {
        // given
        LocalDateTime startTime = LocalDateTime.of(2024, 12, 1, 14, 0);
        LocalDateTime endTime = LocalDateTime.of(2024, 12, 1, 15, 0);
        String excludeReserveId = "reserve123";
        
        // 다른 예약이 이미 존재하는 상황 시뮬레이션
        Reservation otherReservation = Reservation.create(meetingRoom, user, 3, startTime, endTime, 10000.0f);
        // Reflection을 사용하여 reserveId 설정 (테스트 목적)
        try {
            java.lang.reflect.Field reserveIdField = Reservation.class.getDeclaredField("reserveId");
            reserveIdField.setAccessible(true);
            reserveIdField.set(otherReservation, "other123");
        } catch (Exception e) {
            // Reflection 실패 시 다른 방법 사용
        }
        
        when(reservationRepository.findConflictingReservationsExcluding(
                any(), any(), any(), any(), any())).thenReturn(Arrays.asList(otherReservation));

        // when
        boolean isAvailable = reservationService.isReservationAvailableExcluding(1L, startTime, endTime, excludeReserveId);

        // then
        assertThat(isAvailable).isFalse();
    }

    @Test
    @DisplayName("사용자를 찾을 수 없는 경우 예외 발생")
    void createReservation_UserNotFound() {
        // given
        when(userRepository.findById("user123")).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> reservationService.createReservation(meetingRoom, command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("사용자를 찾을 수 없습니다.");
    }
} 