package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content; // 富文本内容

    private String type; // e.g., MEETING, ACADEMIC, SYSTEM, ACTIVITY

    private LocalDateTime createdAt;
    
    private LocalDateTime deadline; // 截止时间

    @ManyToOne
    private User creator;

    private String attachments; // 附件列表，存储为 JSON 字符串或路径

    private Boolean isImportant = false; // 是否重要事务

    @Enumerated(EnumType.STRING)
    private TargetType targetType = TargetType.ALL;

    private String targetIds; // 目标ID列表 (班级ID, 用户ID等)，逗号分隔

    public enum TargetType {
        ALL, CLASS, ROLE, SPECIFIC_USERS
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
