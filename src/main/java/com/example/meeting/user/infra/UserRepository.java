package com.example.meeting.user.infra;

import com.example.meeting.user.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
} 