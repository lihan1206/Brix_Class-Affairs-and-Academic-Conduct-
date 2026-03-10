package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class WarningRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ruleName;
    private String ruleType; // ATTENDANCE, GRADE, HOMEWORK
    private Double threshold; // 阈值 (e.g., 60.0 for grade, 3 for attendance count)
    private String level; // GENERAL, IMPORTANT, URGENT
    private String description; // 规则描述
    private Boolean enabled;
}
