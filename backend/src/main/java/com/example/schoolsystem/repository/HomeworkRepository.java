package com.example.schoolsystem.repository;

import com.example.schoolsystem.entity.Homework;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HomeworkRepository extends JpaRepository<Homework, Long> {
    List<Homework> findByClassInfoId(Long classInfoId);
}
