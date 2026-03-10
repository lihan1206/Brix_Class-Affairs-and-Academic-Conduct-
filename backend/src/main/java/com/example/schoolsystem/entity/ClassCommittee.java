package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class ClassCommittee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private ClassInfo classInfo;

    @ManyToOne
    private User student;

    private String position; // 职位 (班长, 团支书, etc.)
    private String responsibilities; // 职责
    private String contactInfo; // 联系方式
}
