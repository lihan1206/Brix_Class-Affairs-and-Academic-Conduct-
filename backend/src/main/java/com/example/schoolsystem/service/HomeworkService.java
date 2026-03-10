package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.Homework;
import com.example.schoolsystem.entity.HomeworkSubmission;
import com.example.schoolsystem.entity.User;
import com.example.schoolsystem.repository.HomeworkRepository;
import com.example.schoolsystem.repository.HomeworkSubmissionRepository;
import com.example.schoolsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class HomeworkService {

    @Autowired
    private HomeworkRepository homeworkRepository;
    
    @Autowired
    private HomeworkSubmissionRepository submissionRepository;
    
    @Autowired
    private UserRepository userRepository;

    public List<Homework> findByClassId(Long classId) {
        return homeworkRepository.findByClassInfoId(classId);
    }

    public Homework save(Homework homework) {
        return homeworkRepository.save(homework);
    }

    public void delete(Long id) {
        homeworkRepository.deleteById(id);
    }
    
    // Submission methods
    
    public HomeworkSubmission submitHomework(Long homeworkId, Long studentId, String content, String fileUrls) {
        Optional<HomeworkSubmission> existing = submissionRepository.findByHomeworkIdAndStudentId(homeworkId, studentId);
        HomeworkSubmission submission = existing.orElse(new HomeworkSubmission());
        
        if (!existing.isPresent()) {
            Homework homework = homeworkRepository.findById(homeworkId).orElseThrow(() -> new RuntimeException("Homework not found"));
            User student = userRepository.findById(studentId).orElseThrow(() -> new RuntimeException("Student not found"));
            submission.setHomework(homework);
            submission.setStudent(student);
        }
        
        submission.setContent(content);
        submission.setFileUrls(fileUrls);
        submission.setSubmissionTime(LocalDateTime.now());
        
        return submissionRepository.save(submission);
    }
    
    public HomeworkSubmission gradeHomework(Long submissionId, Double score, String comment) {
        HomeworkSubmission submission = submissionRepository.findById(submissionId)
            .orElseThrow(() -> new RuntimeException("Submission not found"));
        submission.setScore(score);
        submission.setComment(comment);
        return submissionRepository.save(submission);
    }
    
    public List<HomeworkSubmission> getHomeworkSubmissions(Long homeworkId) {
        return submissionRepository.findByHomeworkId(homeworkId);
    }
    
    public List<HomeworkSubmission> getStudentSubmissions(Long studentId) {
        return submissionRepository.findByStudentId(studentId);
    }
}
