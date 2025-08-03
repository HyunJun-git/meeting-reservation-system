package com.example.meeting.meetingroom.application;

import com.example.meeting.meetingroom.domain.MeetingRoomService;
import com.example.meeting.meetingroom.domain.entity.MeetingRoom;
import com.example.meeting.meetingroom.ui.dto.MeetingRoomResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class MeetingRoomQueryService {

    private final MeetingRoomService meetingRoomService;

    public List<MeetingRoomResponse> getAllMeetingRooms() {
        List<MeetingRoom> rooms = meetingRoomService.findAll();

        return rooms.stream()
                .map(room -> {
                    boolean isAvailable = meetingRoomService.isCurrentlyAvailable(room.getRoomId());
                    String status = isAvailable ? "AVAILABLE" : "RESERVED";
                    return MeetingRoomResponse.from(room, status);
                })
                .collect(Collectors.toList());
    }
}
