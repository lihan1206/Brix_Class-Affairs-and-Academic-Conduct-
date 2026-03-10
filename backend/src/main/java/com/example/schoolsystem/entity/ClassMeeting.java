package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class ClassMeeting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private ClassInfo classInfo;

    private String title; // 主题
    private LocalDateTime meetingTime; // 时间
    private String location; // 地点
    private String host; // 主持人
    
    @Column(columnDefinition = "TEXT")
    private String content; // 内容

    private Boolean isImportant; // 重要事项标记
}
