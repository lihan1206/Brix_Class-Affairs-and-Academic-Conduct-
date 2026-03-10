package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.Homework;
import com.example.schoolsystem.entity.HomeworkSubmission;
import com.example.schoolsystem.service.HomeworkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/homework")
public class HomeworkController {

    @Autowired
    private HomeworkService homeworkService;

    @GetMapping("/class/{classId}")
    public List<Homework> getByClassId(@PathVariable Long classId) {
        return homeworkService.findByClassId(classId);
    }

    @PostMapping
    public Homework create(@RequestBody Homework homework) {
        return homeworkService.save(homework);
    }

    @PutMapping("/{id}")
    public Homework update(@PathVariable Long id, @RequestBody Homework homework) {
        homework.setId(id);
        return homeworkService.save(homework);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        homeworkService.delete(id);
    }
    
    // Submission endpoints
    
    @PostMapping("/{homeworkId}/submit")
    public HomeworkSubmission submit(@PathVariable Long homeworkId, @RequestBody Map<String, Object> body, jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        Long studentId;
        
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            studentId = user.getId();
        } else {
            if (body.get("studentId") != null) {
                studentId = Long.valueOf(body.get("studentId").toString());
            } else if (user != null) {
                studentId = user.getId();
            } else {
                throw new RuntimeException("Student ID required");
            }
        }

        String content = (String) body.get("content");
        String fileUrls = (String) body.get("fileUrls");
        return homeworkService.submitHomework(homeworkId, studentId, content, fileUrls);
    }
    
    @PostMapping("/submission/{submissionId}/grade")
    public HomeworkSubmission grade(@PathVariable Long submissionId, @RequestBody Map<String, Object> body) {
        Double score = Double.valueOf(body.get("score").toString());
        String comment = (String) body.get("comment");
        return homeworkService.gradeHomework(submissionId, score, comment);
    }
    
    @GetMapping("/{homeworkId}/submissions")
    public List<HomeworkSubmission> getSubmissions(@PathVariable Long homeworkId, jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            throw new RuntimeException("Access denied");
        }
        return homeworkService.getHomeworkSubmissions(homeworkId);
    }
    
    @GetMapping("/student/{studentId}/submissions")
    public List<HomeworkSubmission> getStudentSubmissions(@PathVariable Long studentId, jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            if (!user.getId().equals(studentId)) {
                throw new RuntimeException("Access denied");
            }
        }
        return homeworkService.getStudentSubmissions(studentId);
    }
}
