package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String type;

    private LocalDateTime deadline;

    private LocalDateTime createdAt;

    @ManyToOne
    private User creator;
    
    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
