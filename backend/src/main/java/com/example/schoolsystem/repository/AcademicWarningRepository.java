package com.example.schoolsystem.repository;

import com.example.schoolsystem.entity.AcademicWarning;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AcademicWarningRepository extends JpaRepository<AcademicWarning, Long> {
    List<AcademicWarning> findByStudentId(Long studentId);
    List<AcademicWarning> findByStatus(AcademicWarning.WarningStatus status);
}
