package com.example.meeting.meetingroom.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MeetingRoom {

    @Id
    @Column(name = "room_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roomId;

    private String roomName;
    private int capability;
    private int cost;

    public float calculateCost(LocalDateTime start, LocalDateTime end) {
        Duration duration = Duration.between(start, end);
        double hours = duration.toMinutes() / 60.0; // 분 단위로 계산 후 시간으로 변환
        return (float) (hours * this.cost);
    }
}