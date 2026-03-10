package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.ClassMeeting;
import com.example.schoolsystem.repository.ClassMeetingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClassMeetingService {

    @Autowired
    private ClassMeetingRepository classMeetingRepository;

    public List<ClassMeeting> findByClassId(Long classId) {
        return classMeetingRepository.findByClassInfoId(classId);
    }

    public ClassMeeting save(ClassMeeting classMeeting) {
        return classMeetingRepository.save(classMeeting);
    }

    public void delete(Long id) {
        classMeetingRepository.deleteById(id);
    }
}
