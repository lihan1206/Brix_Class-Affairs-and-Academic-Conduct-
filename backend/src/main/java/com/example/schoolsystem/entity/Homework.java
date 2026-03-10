package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Homework {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private ClassInfo classInfo;

    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private LocalDateTime deadline;
    private String subject;
    
    private Double maxScore;
    
    @Column(columnDefinition = "TEXT")
    private String requirements;
    
    private LocalDateTime createTime = LocalDateTime.now();
}
