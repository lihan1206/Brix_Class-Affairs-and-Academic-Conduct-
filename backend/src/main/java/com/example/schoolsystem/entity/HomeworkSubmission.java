package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class HomeworkSubmission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Homework homework;

    @ManyToOne
    private User student;

    private LocalDateTime submissionTime;
    
    @Column(columnDefinition = "TEXT")
    private String content; // Text content or description
    
    private String fileUrls; // Comma separated URLs for multiple files

    private Double score;
    
    @Column(columnDefinition = "TEXT")
    private String comment; // Teacher's comment
}
