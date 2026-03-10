package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.*;
import com.example.schoolsystem.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicWarningService {

    @Autowired
    private AcademicWarningRepository warningRepository;

    @Autowired
    private WarningInterventionRepository interventionRepository;

    @Autowired
    private WarningRuleRepository warningRuleRepository;

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.example.schoolsystem.repository.HomeworkRepository homeworkRepository;

    @Autowired
    private com.example.schoolsystem.repository.HomeworkSubmissionRepository homeworkSubmissionRepository;

    public List<AcademicWarning> getAllWarnings() {
        return warningRepository.findAll();
    }
    
    public List<AcademicWarning> getStudentWarnings(Long studentId) {
        return warningRepository.findByStudentId(studentId);
    }

    @Transactional
    public void generateWarnings() {
        List<WarningRule> rules = warningRuleRepository.findAll();
        List<User> students = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.STUDENT)
                .collect(Collectors.toList());

        for (User student : students) {
            for (WarningRule rule : rules) {
                if (!rule.getEnabled()) continue;

                if ("GRADE".equals(rule.getRuleType())) {
                    checkGradeWarning(student, rule);
                } else if ("ATTENDANCE".equals(rule.getRuleType())) {
                    checkAttendanceWarning(student, rule);
                } else if ("HOMEWORK".equals(rule.getRuleType())) {
                    checkHomeworkWarning(student, rule);
                }
            }
        }
    }

    private void checkHomeworkWarning(User student, WarningRule rule) {
        if (student.getClassInfo() == null) return;
        List<Homework> homeworks = homeworkRepository.findByClassInfoId(student.getClassInfo().getId());
        long missingCount = 0;
        for (Homework hw : homeworks) {
            if (hw.getDeadline().isBefore(LocalDateTime.now())) {
                boolean submitted = homeworkSubmissionRepository.existsByHomeworkIdAndStudentId(hw.getId(), student.getId());
                if (!submitted) {
                    missingCount++;
                }
            }
        }
        
        if (missingCount >= rule.getThreshold()) {
             createWarningIfNotExists(student, rule, 
                "Missing homework count is " + missingCount + ", reached " + rule.getThreshold());
        }
    }

    private void checkGradeWarning(User student, WarningRule rule) {
        List<Grade> grades = gradeRepository.findByStudentId(student.getId());
        for (Grade grade : grades) {
            if (grade.getTotalScore() != null && grade.getTotalScore() < rule.getThreshold()) {
                createWarningIfNotExists(student, rule, 
                    "Grade in " + grade.getSubject() + " is " + grade.getTotalScore() + ", below " + rule.getThreshold());
            }
        }
    }

    private void checkAttendanceWarning(User student, WarningRule rule) {
        List<Attendance> attendances = attendanceRepository.findByStudentId(student.getId());
        long absentCount = attendances.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                .count();
        
        if (absentCount >= rule.getThreshold()) {
            createWarningIfNotExists(student, rule, 
                "Absent count is " + absentCount + ", reached " + rule.getThreshold());
        }
    }

    private void createWarningIfNotExists(User student, WarningRule rule, String reason) {
        // Simple check to avoid duplicates for the same rule and student (this logic can be improved)
        // For now, we just create it. In a real system, we'd check if a PENDING warning already exists for this rule.
        List<AcademicWarning> existing = warningRepository.findByStudentId(student.getId());
        boolean exists = existing.stream()
                .anyMatch(w -> w.getWarningRule().getId().equals(rule.getId()) && w.getStatus() == AcademicWarning.WarningStatus.PENDING);
        
        if (!exists) {
            AcademicWarning warning = new AcademicWarning();
            warning.setStudent(student);
            warning.setWarningRule(rule);
            warning.setReason(reason);
            warning.setStatus(AcademicWarning.WarningStatus.PENDING);
            warning.setWarningDate(LocalDateTime.now());
            warningRepository.save(warning);
        }
    }
    
    public AcademicWarning updateStatus(Long id, AcademicWarning.WarningStatus status) {
        AcademicWarning warning = warningRepository.findById(id).orElseThrow();
        warning.setStatus(status);
        return warningRepository.save(warning);
    }

    public void deleteWarning(Long id) {
        warningRepository.deleteById(id);
    }

    public void deleteBatch(List<Long> ids) {
        warningRepository.deleteAllById(ids);
    }
    
    public WarningIntervention addIntervention(WarningIntervention intervention) {
        return interventionRepository.save(intervention);
    }
    
    public List<WarningIntervention> getInterventions(Long warningId) {
        return interventionRepository.findByWarningId(warningId);
    }

    public long testRule(WarningRule rule) {
        List<User> students = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.STUDENT)
                .collect(Collectors.toList());

        long matchCount = 0;
        for (User student : students) {
            boolean matches = false;
            if ("GRADE".equals(rule.getRuleType())) {
                matches = checkGradeMatch(student, rule);
            } else if ("ATTENDANCE".equals(rule.getRuleType())) {
                matches = checkAttendanceMatch(student, rule);
            } else if ("HOMEWORK".equals(rule.getRuleType())) {
                matches = checkHomeworkMatch(student, rule);
            }
            if (matches) matchCount++;
        }
        return matchCount;
    }

    private boolean checkGradeMatch(User student, WarningRule rule) {
        List<Grade> grades = gradeRepository.findByStudentId(student.getId());
        for (Grade grade : grades) {
            if (grade.getTotalScore() != null && grade.getTotalScore() < rule.getThreshold()) {
                return true;
            }
        }
        return false;
    }

    private boolean checkAttendanceMatch(User student, WarningRule rule) {
        List<Attendance> attendances = attendanceRepository.findByStudentId(student.getId());
        long absentCount = attendances.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                .count();
        return absentCount >= rule.getThreshold();
    }

    private boolean checkHomeworkMatch(User student, WarningRule rule) {
        if (student.getClassInfo() == null) return false;
        List<Homework> homeworks = homeworkRepository.findByClassInfoId(student.getClassInfo().getId());
        long missingCount = 0;
        for (Homework hw : homeworks) {
            if (hw.getDeadline().isBefore(LocalDateTime.now())) {
                boolean submitted = homeworkSubmissionRepository.existsByHomeworkIdAndStudentId(hw.getId(), student.getId());
                if (!submitted) {
                    missingCount++;
                }
            }
        }
        return missingCount >= rule.getThreshold();
    }
}
