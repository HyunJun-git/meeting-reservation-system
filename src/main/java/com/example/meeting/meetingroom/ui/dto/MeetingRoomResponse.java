package com.example.meeting.meetingroom.ui.dto;

import com.example.meeting.meetingroom.domain.entity.MeetingRoom;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MeetingRoomResponse {

    private Long roomId;
    private String roomName;
    private int capability;
    private int cost;
    private String status;

    public static MeetingRoomResponse from(MeetingRoom entity, String status) {
        return new MeetingRoomResponse(
                entity.getRoomId(),
                entity.getRoomName(),
                entity.getCapability(),
                entity.getCost(),
                status
        );
    }
}