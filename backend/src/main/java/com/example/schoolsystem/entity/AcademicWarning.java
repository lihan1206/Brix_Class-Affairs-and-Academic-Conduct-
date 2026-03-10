package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class AcademicWarning {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User student;

    @ManyToOne
    private WarningRule warningRule;

    private LocalDateTime warningDate = LocalDateTime.now();

    @Column(columnDefinition = "TEXT")
    private String reason; // e.g., "Math score 55 < 60", "Absent 5 times > 3"

    @Enumerated(EnumType.STRING)
    private WarningStatus status = WarningStatus.PENDING; // PENDING, PROCESSED, IGNORED
    
    public enum WarningStatus {
        PENDING, PROCESSED, IGNORED
    }
}
