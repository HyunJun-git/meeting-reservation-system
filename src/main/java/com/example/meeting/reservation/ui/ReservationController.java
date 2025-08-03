package com.example.meeting.reservation.ui;

import com.example.meeting.common.dto.ApiResponse;
import com.example.meeting.reservation.application.ReservationQueryService;
import com.example.meeting.reservation.ui.dto.ReservationQueryResponse;
import com.example.meeting.reservation.ui.dto.ReservationResponse;
import com.example.meeting.reservation.ui.dto.ReservationUpdateRequest;
import com.example.meeting.payment.application.service.PaymentIntegrationService;
import com.example.meeting.payment.domain.enums.PaymentProviderType;
import com.example.meeting.payment.domain.result.PaymentResult;
import com.example.meeting.payment.ui.dto.request.PaymentRequest;
import com.example.meeting.payment.ui.dto.response.PaymentResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.meeting.reservation.application.ReservationCommandService;
import com.example.meeting.reservation.ui.dto.ReservationRequest;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/reservations")
@Tag(name = "Reservation", description = "회의실 예약 관련 API")
public class ReservationController {

    private final ReservationCommandService reservationCommandService;
    private final ReservationQueryService reservationQueryService;
    private final PaymentIntegrationService paymentIntegrationService;

    // 1. 예약 생성
    @PostMapping
    public ResponseEntity<ApiResponse<ReservationResponse>> createReservation(@RequestBody @Valid ReservationRequest request) {
        ReservationResponse response = reservationCommandService.createReservation(request);
        return ResponseEntity.ok(ApiResponse.success(response, "예약이 성공적으로 생성되었습니다."));
    }

    // 2. 예약 조회
    @GetMapping("/{reserveId}")
    public ResponseEntity<ApiResponse<ReservationQueryResponse>> getReservation(@PathVariable String reserveId) {
        ReservationQueryResponse response = reservationQueryService.getReservation(reserveId);
        return ResponseEntity.ok(ApiResponse.success(response, "예약 정보를 성공적으로 조회했습니다."));
    }

    // 3. 예약 수정
    @PutMapping
    public ResponseEntity<ApiResponse<ReservationResponse>> updateReservation(
            @RequestBody @Valid ReservationUpdateRequest request) {
        ReservationResponse response = reservationCommandService.updateReservation(request);
        return ResponseEntity.ok(ApiResponse.success(response, "예약이 성공적으로 수정되었습니다."));
    }

    // 4. 예약 취소
    @DeleteMapping("/{reserveId}")
    public ResponseEntity<ApiResponse<Void>> cancelReservation(@PathVariable String reserveId) {
        reservationCommandService.cancelReservation(reserveId);
        return ResponseEntity.ok(ApiResponse.success(null, "예약이 성공적으로 취소되었습니다."));
    }
}