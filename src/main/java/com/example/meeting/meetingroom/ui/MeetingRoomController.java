package com.example.meeting.meetingroom.ui;

import com.example.meeting.common.dto.ApiResponse;
import com.example.meeting.meetingroom.application.MeetingRoomQueryService;
import com.example.meeting.meetingroom.ui.dto.MeetingRoomResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/meeting-rooms")
@Tag(name = "MeetingRoom", description = "회의실 조회 API")
public class MeetingRoomController {

    private final MeetingRoomQueryService meetingRoomQueryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MeetingRoomResponse>>> getAllMeetingRooms() {
        try {
            List<MeetingRoomResponse> rooms = meetingRoomQueryService.getAllMeetingRooms();
            return ResponseEntity.ok(ApiResponse.success(rooms, "회의실 목록을 성공적으로 조회했습니다."));
        } catch (Exception e) {
            throw e;
        }
    }
}
