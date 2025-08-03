package com.example.meeting.payment.domain.entity;

import com.example.meeting.reservation.domain.entity.Reservation;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

    @Id
    private String paymentId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reserve_id")
    private Reservation reservation;

    private int amount;
    private String paymentMethod;
    private LocalDateTime paymentDate;
    private String status; // PENDING, COMPLETED, FAILED, CANCELLED

    public Payment(String paymentId, Reservation reservation, int amount, String paymentMethod) {
        this.paymentId = paymentId;
        this.reservation = reservation;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentDate = LocalDateTime.now();
        this.status = "PENDING";
    }

    public static Payment create(String paymentId, Reservation reservation, int amount, String paymentMethod) {
        return new Payment(paymentId, reservation, amount, paymentMethod);
    }

    public void complete() {
        this.status = "COMPLETED";
    }

    public void fail() {
        this.status = "FAILED";
    }

    public void cancel() {
        this.status = "CANCELLED";
    }
}
