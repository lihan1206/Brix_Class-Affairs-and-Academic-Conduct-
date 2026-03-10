package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class WarningIntervention {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private AcademicWarning warning;

    private LocalDateTime interventionTime = LocalDateTime.now();
    
    private String method; // 谈话, 家长通知, 辅导
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    private String result; // 有效, 无效, 待观察
    
    @Column(columnDefinition = "TEXT")
    private String studentFeedback;
    
    @ManyToOne
    private User teacher;
}
