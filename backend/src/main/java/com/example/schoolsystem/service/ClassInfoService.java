package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.ClassInfo;
import com.example.schoolsystem.repository.ClassInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClassInfoService {

    @Autowired
    private ClassInfoRepository classInfoRepository;

    @Autowired
    private com.example.schoolsystem.repository.UserRepository userRepository;

    public List<ClassInfo> getAllClasses() {
        return classInfoRepository.findAll();
    }

    public ClassInfo getClassById(Long id) {
        return classInfoRepository.findById(id).orElseThrow(() -> new RuntimeException("Class not found"));
    }

    public ClassInfo createClass(ClassInfo classInfo) {
        return classInfoRepository.save(classInfo);
    }

    public ClassInfo updateClass(Long id, ClassInfo classInfo) {
        ClassInfo existing = classInfoRepository.findById(id).orElseThrow(() -> new RuntimeException("Class not found"));
        existing.setClassName(classInfo.getClassName());
        existing.setMajor(classInfo.getMajor());
        existing.setGradeLevel(classInfo.getGradeLevel());
        existing.setEnrollmentYear(classInfo.getEnrollmentYear());
        existing.setHomeroomTeacher(classInfo.getHomeroomTeacher());
        return classInfoRepository.save(existing);
    }

    public void deleteClass(Long id) {
        if (userRepository.existsByClassInfoId(id)) {
            throw new RuntimeException("该班级下尚有学生，无法删除。请先移除学生。");
        }
        classInfoRepository.deleteById(id);
    }

    public void batchDelete(List<Long> ids) {
        for (Long id : ids) {
            if (userRepository.existsByClassInfoId(id)) {
                ClassInfo cls = classInfoRepository.findById(id).orElse(null);
                String name = (cls != null) ? cls.getClassName() : String.valueOf(id);
                throw new RuntimeException("班级 [" + name + "] 下尚有学生，无法删除。");
            }
        }
        classInfoRepository.deleteAllById(ids);
    }

    public void saveBatch(List<com.example.schoolsystem.dto.ClassInfoExcelDTO> dtos) {
        List<ClassInfo> classInfos = dtos.stream().map(dto -> {
            ClassInfo classInfo = new ClassInfo();
            classInfo.setClassName(dto.getClassName());
            classInfo.setMajor(dto.getMajor());
            classInfo.setGradeLevel(dto.getGradeLevel());
            classInfo.setEnrollmentYear(dto.getEnrollmentYear());
            return classInfo;
        }).collect(java.util.stream.Collectors.toList());
        classInfoRepository.saveAll(classInfos);
    }
}
