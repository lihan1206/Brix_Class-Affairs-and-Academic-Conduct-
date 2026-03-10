package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_logs")
@Data
public class SystemLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String operation;
    private String method;
    private String params;
    private String ip;
    private String status;
    private String error;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    private Long executionTime;
}
