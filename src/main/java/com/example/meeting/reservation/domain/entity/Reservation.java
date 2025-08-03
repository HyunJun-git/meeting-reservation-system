package com.example.meeting.reservation.domain.entity;

import com.example.meeting.meetingroom.domain.entity.MeetingRoom;
import com.example.meeting.payment.domain.entity.Payment;
import com.example.meeting.reservation.domain.PaymentStatus;
import com.example.meeting.reservation.domain.ReservationStatus;
import com.example.meeting.user.domain.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String reserveId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private MeetingRoom meetingRoom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private int numberOfPeople;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private float cost;

    @Enumerated(EnumType.STRING)
    private ReservationStatus reservationStatus;
    private String paymentId;

    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Payment payment;

    public Reservation(MeetingRoom meetingRoom, User user, int numberOfPeople,
                       LocalDateTime startTime, LocalDateTime endTime,
                       float cost, ReservationStatus reservationStatus) {
        this.meetingRoom = meetingRoom;
        this.user = user;
        this.numberOfPeople = numberOfPeople;
        this.startTime = startTime;
        this.endTime = endTime;
        this.cost = cost;
        this.reservationStatus = reservationStatus;
    }

    public static Reservation create(MeetingRoom meetingRoom, User user, int numberOfPeople,
                                     LocalDateTime startTime, LocalDateTime endTime, float cost) {
        return new Reservation(
                meetingRoom,
                user,
                numberOfPeople,
                startTime,
                endTime,
                cost,
                ReservationStatus.PENDING
        );
    }

    public void confirm() {
        this.reservationStatus = ReservationStatus.CONFIRMED;
    }

    public boolean isPaid() {
        return this.paymentId != null;
    }

    // 예약 취소 - 결제 완료된 예약은 취소 불가
    public void cancel() {
        if (this.reservationStatus == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("이미 취소된 예약입니다.");
        }
        
        if (this.reservationStatus == ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("결제가 완료된 예약은 취소할 수 없습니다.");
        }
        
        this.reservationStatus = ReservationStatus.CANCELLED;
    }

    // 결제 확인
    public void confirmPayment(String paymentId) {
        this.paymentId = paymentId;
        this.reservationStatus = ReservationStatus.CONFIRMED;
    }

    // 예약 수정
    public void update(LocalDateTime newStartTime, LocalDateTime newEndTime, Integer newNumberOfPeople) {
        // 결제 완료된 예약은 수정 불가
        if (this.reservationStatus == ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("결제가 완료된 예약은 수정할 수 없습니다.");
        }
        
        // 취소된 예약은 수정 불가
        if (this.reservationStatus == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("취소된 예약은 수정할 수 없습니다.");
        }
        
        // 시간 유효성 검증
        if (newStartTime.isAfter(newEndTime)) {
            throw new IllegalArgumentException("시작 시간은 종료 시간보다 빨라야 합니다.");
        }
        
        if (newStartTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("과거 시간으로는 예약할 수 없습니다.");
        }
        
        // 수정 사항 적용
        this.startTime = newStartTime;
        this.endTime = newEndTime;
        
        if (newNumberOfPeople != null) {
            this.numberOfPeople = newNumberOfPeople;
        }
    }
}