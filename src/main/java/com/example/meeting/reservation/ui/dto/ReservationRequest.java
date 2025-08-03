package com.example.meeting.reservation.ui.dto;

import com.example.meeting.reservation.domain.command.CreateReservationCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Getter
@Setter
@Schema(description = "예약 생성 요청")
public class ReservationRequest {
    
    @NotNull(message = "회의실 ID는 필수입니다.")
    @Min(value = 1, message = "회의실 ID는 1 이상이어야 합니다.")
    @Schema(description = "회의실 ID", example = "1")
    private Long roomId;
    
    @NotBlank(message = "사용자 ID는 필수입니다.")
    @Size(min = 1, max = 50, message = "사용자 ID는 1-50자 사이여야 합니다.")
    @Schema(description = "사용자 ID", example = "user123")
    private String userId;
    
    @NotNull(message = "예약 인원 수는 필수입니다.")
    @Min(value = 1, message = "예약 인원 수는 1명 이상이어야 합니다.")
    @Max(value = 100, message = "예약 인원 수는 100명 이하여야 합니다.")
    @Schema(description = "예약 인원 수", example = "5")
    private Integer numberOfPeople;
    
    @NotBlank(message = "시작 시간은 필수입니다.")
    @Pattern(regexp = "^\\d{12}$", message = "시작 시간은 yyyyMMddHHmm 형식이어야 합니다. (예: 202508021400)")
    @Schema(description = "시작 시간 (yyyyMMddHHmm 형식)", example = "202508021400")
    private String startTime;
    
    @NotBlank(message = "종료 시간은 필수입니다.")
    @Pattern(regexp = "^\\d{12}$", message = "종료 시간은 yyyyMMddHHmm 형식이어야 합니다. (예: 202508021500)")
    @Schema(description = "종료 시간 (yyyyMMddHHmm 형식)", example = "202508021500")
    private String endTime;

    public CreateReservationCommand toCommand() {
        return new CreateReservationCommand(userId, numberOfPeople, startTime, endTime);
    }
}