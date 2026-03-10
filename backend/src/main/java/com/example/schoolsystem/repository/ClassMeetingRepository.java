package com.example.schoolsystem.repository;

import com.example.schoolsystem.entity.ClassMeeting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClassMeetingRepository extends JpaRepository<ClassMeeting, Long> {
    List<ClassMeeting> findByClassInfoId(Long classInfoId);
}
