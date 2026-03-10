package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Grade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User student;

    private String subject;
    private Double regularScore; // 平时成绩
    private Double midtermScore; // 期中成绩
    private Double finalScore;   // 期末成绩
    private Double totalScore;   // 总评成绩
    private String semester;
    private String examName;
}
