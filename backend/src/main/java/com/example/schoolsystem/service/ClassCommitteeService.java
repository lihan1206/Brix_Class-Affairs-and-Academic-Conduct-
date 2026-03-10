package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.ClassCommittee;
import com.example.schoolsystem.repository.ClassCommitteeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClassCommitteeService {

    @Autowired
    private ClassCommitteeRepository classCommitteeRepository;

    public List<ClassCommittee> findByClassId(Long classId) {
        return classCommitteeRepository.findByClassInfoId(classId);
    }

    public ClassCommittee save(ClassCommittee classCommittee) {
        return classCommitteeRepository.save(classCommittee);
    }

    public void delete(Long id) {
        classCommitteeRepository.deleteById(id);
    }
}
