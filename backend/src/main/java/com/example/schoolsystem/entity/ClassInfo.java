package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class ClassInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String className;
    private String major;
    private String gradeLevel; // Renamed from grade to avoid confusion
    private Integer enrollmentYear;

    @ManyToOne
    private User homeroomTeacher;
}
