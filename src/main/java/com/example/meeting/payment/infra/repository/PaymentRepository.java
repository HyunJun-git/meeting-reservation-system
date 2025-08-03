package com.example.meeting.payment.infra.repository;

import com.example.meeting.payment.domain.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, String> {
} 