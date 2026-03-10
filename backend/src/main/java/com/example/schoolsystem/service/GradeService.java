package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.Grade;
import com.example.schoolsystem.repository.GradeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Service
public class GradeService {

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private com.example.schoolsystem.repository.UserRepository userRepository;

    public List<Grade> getAllGrades() {
        return gradeRepository.findAll();
    }

    public List<Grade> getGradesByFilter(String subject, String semester) {
        if (subject != null && semester != null) {
            return gradeRepository.findBySubjectAndSemester(subject, semester);
        }
        return gradeRepository.findAll();
    }

    public Grade updateGrade(Long id, Grade grade) {
        Grade existing = gradeRepository.findById(id).orElseThrow(() -> new RuntimeException("Grade not found"));
        existing.setRegularScore(grade.getRegularScore());
        existing.setMidtermScore(grade.getMidtermScore());
        existing.setFinalScore(grade.getFinalScore());
        // Auto-calculate total score: 30% regular, 30% midterm, 40% final
        double total = (grade.getRegularScore() != null ? grade.getRegularScore() * 0.3 : 0) +
                       (grade.getMidtermScore() != null ? grade.getMidtermScore() * 0.3 : 0) +
                       (grade.getFinalScore() != null ? grade.getFinalScore() * 0.4 : 0);
        existing.setTotalScore(total);
        return gradeRepository.save(existing);
    }

    public List<Grade> getAcademicWarnings() {
        return gradeRepository.findByTotalScoreLessThan(60.0);
    }

    public void saveBatch(List<com.example.schoolsystem.dto.GradeExcelDTO> dtos) {
         List<Grade> grades = dtos.stream().map(dto -> {
             Grade grade = new Grade();
             var student = userRepository.findByStudentId(dto.getStudentId()).orElse(null);
             if (student != null) {
                 grade.setStudent(student);
                 grade.setSubject(dto.getSubject());
                 grade.setSemester(dto.getSemester());
                 grade.setRegularScore(dto.getRegularScore());
                 grade.setMidtermScore(dto.getMidtermScore());
                 grade.setFinalScore(dto.getFinalScore());
                 double total = (dto.getRegularScore() != null ? dto.getRegularScore() * 0.3 : 0) +
                                (dto.getMidtermScore() != null ? dto.getMidtermScore() * 0.3 : 0) +
                                (dto.getFinalScore() != null ? dto.getFinalScore() * 0.4 : 0);
                 grade.setTotalScore(total);
                 return grade;
             }
             return null;
         }).filter(g -> g != null).collect(java.util.stream.Collectors.toList());
         gradeRepository.saveAll(grades);
     }

     public List<Map<String, Object>> getGradeDistribution() {
         List<Grade> all = gradeRepository.findAll();
         int excellent = 0;
         int good = 0;
         int medium = 0;
         int pass = 0;
         int fail = 0;
         for (Grade g : all) {
             Double score = g.getTotalScore();
             if (score == null) continue;
             if (score >= 90) excellent++;
             else if (score >= 80) good++;
             else if (score >= 70) medium++;
             else if (score >= 60) pass++;
             else fail++;
         }
         List<Map<String, Object>> result = new ArrayList<>();
         Map<String, Object> m1 = new LinkedHashMap<>();
         m1.put("name", "优秀 (90-100)");
         m1.put("value", excellent);
         result.add(m1);
         Map<String, Object> m2 = new LinkedHashMap<>();
         m2.put("name", "良好 (80-89)");
         m2.put("value", good);
         result.add(m2);
         Map<String, Object> m3 = new LinkedHashMap<>();
         m3.put("name", "中等 (70-79)");
         m3.put("value", medium);
         result.add(m3);
         Map<String, Object> m4 = new LinkedHashMap<>();
         m4.put("name", "及格 (60-69)");
         m4.put("value", pass);
         result.add(m4);
         Map<String, Object> m5 = new LinkedHashMap<>();
         m5.put("name", "不及格 (<60)");
         m5.put("value", fail);
         result.add(m5);
         return result;
     }
     }
