package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.Semester;
import com.example.schoolsystem.repository.SemesterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SemesterService {

    @Autowired
    private SemesterRepository semesterRepository;

    public List<Semester> getAllSemesters() {
        return semesterRepository.findAll();
    }

    @Transactional
    public Semester saveSemester(Semester semester) {
        if (Boolean.TRUE.equals(semester.getIsCurrent())) {
            // Unset current for all others
            semesterRepository.findAll().forEach(s -> {
                if (s.getIsCurrent()) {
                    s.setIsCurrent(false);
                    semesterRepository.save(s);
                }
            });
        }
        return semesterRepository.save(semester);
    }

    public void deleteSemester(Long id) {
        semesterRepository.deleteById(id);
    }

    public void deleteBatch(List<Long> ids) {
        semesterRepository.deleteAllById(ids);
    }
}
