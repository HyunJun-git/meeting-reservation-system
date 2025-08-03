package com.example.meeting.reservation.infra;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.meeting.reservation.domain.entity.Reservation;
import com.example.meeting.reservation.domain.ReservationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, String> {
    
    @Query("SELECT r FROM Reservation r WHERE r.user.userId = :userId")
    List<Reservation> findByUserId(@Param("userId") String userId);
    
    @Query("SELECT r FROM Reservation r WHERE r.meetingRoom.roomId = :roomId")
    List<Reservation> findByRoomId(@Param("roomId") Long roomId);
    
    @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE r.meetingRoom.roomId = :roomId AND r.startTime < :endTime AND r.endTime > :startTime")
    boolean existsByRoomIdAndTimeRange(@Param("roomId") Long roomId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT r FROM Reservation r WHERE r.meetingRoom.roomId = :roomId AND r.reservationStatus IN :statuses AND r.startTime < :endTime AND r.endTime > :startTime")
    List<Reservation> findConflictingReservations(@Param("roomId") Long roomId, @Param("statuses") List<ReservationStatus> statuses, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    // N+1 문제 해결을 위한 Fetch Join 쿼리
    @Query("SELECT r FROM Reservation r " +
           "JOIN FETCH r.meetingRoom " +
           "JOIN FETCH r.user " +
           "WHERE r.reserveId = :reserveId")
    Optional<Reservation> findByIdWithDetails(@Param("reserveId") String reserveId);
    
    // 예약 충돌 검사용 Fetch Join 쿼리
    @Query("SELECT r FROM Reservation r " +
           "JOIN FETCH r.meetingRoom " +
           "WHERE r.meetingRoom.roomId = :roomId " +
           "AND r.reservationStatus IN :statuses " +
           "AND r.startTime < :endTime AND r.endTime > :startTime " +
           "AND r.reserveId != :excludeReserveId")
    List<Reservation> findConflictingReservationsExcluding(
        @Param("roomId") Long roomId,
        @Param("statuses") List<ReservationStatus> statuses,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("excludeReserveId") String excludeReserveId);
}