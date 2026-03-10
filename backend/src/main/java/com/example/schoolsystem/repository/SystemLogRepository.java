package com.example.schoolsystem.repository;

import com.example.schoolsystem.entity.SystemLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

public interface SystemLogRepository extends JpaRepository<SystemLog, Long> {
    Page<SystemLog> findByCreateTimeBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);
    Page<SystemLog> findByUsernameContainingAndCreateTimeBetween(String username, LocalDateTime start, LocalDateTime end, Pageable pageable);
}
