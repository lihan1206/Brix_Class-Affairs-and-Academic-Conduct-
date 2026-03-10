package com.example.schoolsystem.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String fullName;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String studentId;
    private String teacherId;
    
    // Additional fields for student/teacher details
    private String phoneNumber;
    private String parentPhone; // Added for academic warning
    private String email;
    private String dormitory; // For student grouping
    
    @ManyToOne
    private ClassInfo classInfo; // For students

    private String avatar; // Avatar URL

    private boolean active = true;

    @Transient
    private boolean committeeMember;

    @Transient
    @com.fasterxml.jackson.annotation.JsonProperty
    private String token;
}
