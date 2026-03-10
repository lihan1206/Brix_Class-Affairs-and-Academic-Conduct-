package com.example.schoolsystem.repository;

import com.example.schoolsystem.entity.ClassCommittee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClassCommitteeRepository extends JpaRepository<ClassCommittee, Long> {
    List<ClassCommittee> findByClassInfoId(Long classInfoId);
    boolean existsByStudentId(Long studentId);
}
