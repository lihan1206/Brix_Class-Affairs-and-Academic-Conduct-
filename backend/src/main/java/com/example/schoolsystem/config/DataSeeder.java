package com.example.schoolsystem.config;

import com.example.schoolsystem.entity.*;
import com.example.schoolsystem.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class DataSeeder {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    @Transactional
    CommandLineRunner initDatabase(UserRepository userRepository,
                                   ClassInfoRepository classInfoRepository,
                                   AttendanceRepository attendanceRepository,
                                   GradeRepository gradeRepository,
                                   NotificationRepository notificationRepository,
                                   ClassCommitteeRepository classCommitteeRepository,
                                   ClassMeetingRepository classMeetingRepository,
                                   HomeworkRepository homeworkRepository,
                                   HomeworkSubmissionRepository homeworkSubmissionRepository,
                                   WarningRuleRepository warningRuleRepository,
                                   CourseRepository courseRepository,
                                   SemesterRepository semesterRepository,
                                   TransactionRepository transactionRepository,
                                   TransactionReadStatusRepository transactionReadStatusRepository) {
        return args -> {
            // Cleanup existing data to ensure integrity for verification
            cleanupData(userRepository, classInfoRepository, attendanceRepository, gradeRepository, 
                        notificationRepository, classCommitteeRepository, classMeetingRepository, 
                        homeworkRepository, homeworkSubmissionRepository, warningRuleRepository,
                        courseRepository, semesterRepository, transactionRepository, transactionReadStatusRepository);

            // 1. Create Semesters
            Semester sem1 = new Semester();
            sem1.setName("2023-2024-1");
            sem1.setStartDate(LocalDate.of(2023, 9, 1));
            sem1.setEndDate(LocalDate.of(2024, 1, 15));
            sem1.setIsCurrent(false);
            semesterRepository.save(sem1);

            Semester sem2 = new Semester();
            sem2.setName("2023-2024-2");
            sem2.setStartDate(LocalDate.of(2024, 2, 20));
            sem2.setEndDate(LocalDate.of(2024, 7, 10));
            sem2.setIsCurrent(true);
            semesterRepository.save(sem2);

            // 2. Create Courses
            Course javaCourse = createCourse("Java程序设计", "CS101", 4, "Java语言基础与面向对象编程", courseRepository);
            Course dsCourse = createCourse("数据结构", "CS102", 4, "常见数据结构与算法分析", courseRepository);
            Course networkCourse = createCourse("计算机网络", "CS103", 3, "TCP/IP协议栈与网络原理", courseRepository);
            Course osCourse = createCourse("操作系统", "CS104", 4, "进程管理、内存管理与文件系统", courseRepository);
            Course englishCourse = createCourse("大学英语", "EN101", 2, "英语读写听说能力培养", courseRepository);

            // 3. Create Users (Admin & Teachers)
            User admin = createUser("admin", "123456", "系统管理员", Role.ADMIN, null, null, null, userRepository);
            
            User teacherZhang = createUser("teacher1", "123456", "张伟", Role.TEACHER, null, "T001", "13800138001", userRepository);
            User teacherLi = createUser("teacher2", "123456", "李娜", Role.TEACHER, null, "T002", "13800138002", userRepository);
            User teacherWang = createUser("teacher3", "123456", "王强", Role.TEACHER, null, "T003", "13800138003", userRepository);

            // 4. Create Classes
            ClassInfo classSoft = createClass("软件工程2101", "软件工程", "2021", 2021, teacherZhang, classInfoRepository);
            ClassInfo classCS = createClass("计算机科学2102", "计算机科学与技术", "2021", 2021, teacherLi, classInfoRepository);

            // 5. Create Students
            List<User> softStudents = new ArrayList<>();
            String[] softNames = {"赵雷", "钱电", "孙风", "李云", "周雨", "吴雪", "郑霜", "王冰"};
            for (int i = 0; i < softNames.length; i++) {
                User s = createUser("student" + (i + 1), "123456", softNames[i], Role.STUDENT, 
                                   "S202100" + (i + 1), null, "1390013900" + i, userRepository);
                s.setClassInfo(classSoft);
                s.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + s.getUsername());
                s.setParentPhone("1370013700" + i);
                userRepository.save(s);
                softStudents.add(s);
            }

            List<User> csStudents = new ArrayList<>();
            String[] csNames = {"冯露", "陈雾", "褚海", "卫河", "蒋湖", "沈溪", "韩洋", "杨波"};
            for (int i = 0; i < csNames.length; i++) {
                User s = createUser("cs_student" + (i + 1), "123456", csNames[i], Role.STUDENT, 
                                   "S202101" + (i + 1), null, "1390013910" + i, userRepository);
                s.setClassInfo(classCS);
                s.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + s.getUsername());
                s.setParentPhone("1370013710" + i);
                userRepository.save(s);
                csStudents.add(s);
            }

            // 6. Create Warning Rules
            createWarningRule("缺勤预警", "ATTENDANCE", 3.0, "IMPORTANT", warningRuleRepository); // >3 times
            createWarningRule("成绩不及格预警", "GRADE", 60.0, "URGENT", warningRuleRepository); // <60 score

            // 7. Generate Data (Attendance, Grades, Homework)
            Random random = new Random();
            List<User> allStudents = new ArrayList<>();
            allStudents.addAll(softStudents);
            allStudents.addAll(csStudents);

            // Attendance
            for (User s : allStudents) {
                for (int i = 0; i < 5; i++) {
                    Attendance att = new Attendance();
                    att.setStudent(s);
                    att.setClassInfo(s.getClassInfo());
                    att.setSubject(i % 2 == 0 ? "Java程序设计" : "数据结构");
                    att.setDate(LocalDate.now().minusDays(random.nextInt(10)));
                    // 10% chance of being late or absent
                    int status = random.nextInt(10);
                    if (status == 0) att.setStatus(AttendanceStatus.ABSENT);
                    else if (status == 1) att.setStatus(AttendanceStatus.LATE);
                    else att.setStatus(AttendanceStatus.NORMAL);
                    attendanceRepository.save(att);
                }
            }
            
            // Create a "problem student" with many absences
            User problemStudent = softStudents.get(0); // 赵雷
            for (int i = 0; i < 4; i++) {
                Attendance att = new Attendance();
                att.setStudent(problemStudent);
                att.setClassInfo(problemStudent.getClassInfo());
                att.setSubject("Java程序设计");
                att.setDate(LocalDate.now().minusDays(i + 1));
                att.setStatus(AttendanceStatus.ABSENT);
                attendanceRepository.save(att);
            }

            // Grades
            for (User s : allStudents) {
                createGrade(s, "Java程序设计", 60.0 + random.nextInt(40), "2023-2024-1", "期末考试", gradeRepository);
                createGrade(s, "数据结构", 55.0 + random.nextInt(45), "2023-2024-1", "期末考试", gradeRepository);
                createGrade(s, "计算机网络", 70.0 + random.nextInt(30), "2023-2024-1", "期末考试", gradeRepository);
            }
            // Problem student fails
            createGrade(problemStudent, "操作系统", 45.0, "2023-2024-1", "期末考试", gradeRepository);

            // Homework & Submissions
            Homework hw1 = createHomework(classSoft, "Java Swing计算器", "使用Swing实现简单计算器", "Java程序设计", LocalDateTime.now().plusDays(3), homeworkRepository);
            Homework hw2 = createHomework(classCS, "二叉树遍历", "实现前序、中序、后序遍历", "数据结构", LocalDateTime.now().minusDays(1), homeworkRepository);

            for (User s : softStudents) {
                if (random.nextBoolean()) { // Randomly submit
                    HomeworkSubmission sub = new HomeworkSubmission();
                    sub.setHomework(hw1);
                    sub.setStudent(s);
                    sub.setContent("已完成，代码见附件");
                    sub.setSubmissionTime(LocalDateTime.now());
                    sub.setScore(random.nextBoolean() ? 85.0 : null);
                    sub.setComment(sub.getScore() != null ? "做得不错" : null);
                    // sub.setStatus("SUBMITTED");
                    homeworkSubmissionRepository.save(sub);
                }
            }

            // Notifications
            createNotification("系统上线通知", "智慧校园管理系统已正式上线，欢迎各位师生使用。", "NOTICE", admin, notificationRepository);
            createNotification("期末考试安排", "请各位同学登录教务系统查看考试安排。", "NOTICE", admin, notificationRepository);
            createNotification("缴费提醒", "请于本周五前完成教材费缴纳。", "REMINDER", admin, notificationRepository);

            // Class Committee
            createCommittee(classSoft, softStudents.get(1), "班长", "负责全面工作", "13900139001", classCommitteeRepository);
            createCommittee(classSoft, softStudents.get(2), "学习委员", "负责收发作业", "13900139002", classCommitteeRepository);

            // Class Meeting
            ClassMeeting meeting = new ClassMeeting();
            meeting.setClassInfo(classSoft);
            meeting.setTitle("新学期班会");
            meeting.setMeetingTime(LocalDateTime.now().minusDays(10));
            meeting.setLocation("A-203");
            meeting.setHost("张伟");
            meeting.setContent("强调考勤纪律和学风建设。");
            meeting.setIsImportant(true);
            classMeetingRepository.save(meeting);

            logger.info("Data Seeding Completed Successfully!");
        };
    }

    private void cleanupData(UserRepository userRepository, ClassInfoRepository classInfoRepository, 
                           AttendanceRepository attendanceRepository, GradeRepository gradeRepository, 
                           NotificationRepository notificationRepository, ClassCommitteeRepository classCommitteeRepository, 
                           ClassMeetingRepository classMeetingRepository, HomeworkRepository homeworkRepository, 
                           HomeworkSubmissionRepository homeworkSubmissionRepository, WarningRuleRepository warningRuleRepository,
                           CourseRepository courseRepository, SemesterRepository semesterRepository,
                           TransactionRepository transactionRepository, TransactionReadStatusRepository transactionReadStatusRepository) {
        
        // Break relationships first
        List<User> users = userRepository.findAll();
        for (User u : users) {
            u.setClassInfo(null);
        }
        userRepository.saveAll(users);

        List<ClassInfo> classes = classInfoRepository.findAll();
        for (ClassInfo c : classes) {
            c.setHomeroomTeacher(null);
        }
        classInfoRepository.saveAll(classes);

        // Delete in order
        transactionReadStatusRepository.deleteAll();
        transactionRepository.deleteAll();
        homeworkSubmissionRepository.deleteAll();
        homeworkRepository.deleteAll();
        gradeRepository.deleteAll();
        attendanceRepository.deleteAll();
        classCommitteeRepository.deleteAll();
        classMeetingRepository.deleteAll();
        notificationRepository.deleteAll();
        warningRuleRepository.deleteAll();
        
        userRepository.deleteAll();
        classInfoRepository.deleteAll();
        courseRepository.deleteAll();
        semesterRepository.deleteAll();
    }

    // Helper for hashing (duplicate from UserService, or make UserService a bean dependency)
    // For simplicity, verify UserService's algorithm matches.
    private String hashPassword(String password) {
         try {
             java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
             byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
             StringBuilder hexString = new StringBuilder();
             for (byte b : hash) {
                 String hex = Integer.toHexString(0xff & b);
                 if (hex.length() == 1) hexString.append('0');
                 hexString.append(hex);
             }
             return hexString.toString();
         } catch (Exception e) {
             throw new RuntimeException(e);
         }
    }

    private User createUser(String username, String password, String fullName, Role role, 
                          String studentId, String teacherId, String phone, UserRepository repo) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(hashPassword(password));
        user.setFullName(fullName);
        user.setRole(role);
        user.setStudentId(studentId);
        user.setTeacherId(teacherId);
        user.setPhoneNumber(phone);
        user.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + username);
        user.setActive(true);
        return repo.save(user);
    }

    private ClassInfo createClass(String name, String major, String gradeLevel, Integer year, User teacher, ClassInfoRepository repo) {
        ClassInfo c = new ClassInfo();
        c.setClassName(name);
        c.setMajor(major);
        c.setGradeLevel(gradeLevel);
        c.setEnrollmentYear(year);
        c.setHomeroomTeacher(teacher);
        return repo.save(c);
    }

    private Course createCourse(String name, String code, Integer credits, String desc, CourseRepository repo) {
        Course c = new Course();
        c.setName(name);
        c.setCode(code);
        c.setCredits(credits);
        c.setDescription(desc);
        return repo.save(c);
    }

    private void createWarningRule(String name, String type, Double threshold, String level, WarningRuleRepository repo) {
        WarningRule rule = new WarningRule();
        rule.setRuleName(name);
        rule.setRuleType(type);
        rule.setThreshold(threshold);
        rule.setLevel(level);
        rule.setEnabled(true);
        repo.save(rule);
    }

    private void createGrade(User student, String subject, Double score, String semester, String examName, GradeRepository repo) {
        Grade g = new Grade();
        g.setStudent(student);
        g.setSubject(subject);
        g.setTotalScore(score);
        g.setSemester(semester);
        g.setExamName(examName);
        repo.save(g);
    }

    private Homework createHomework(ClassInfo classInfo, String title, String desc, String subject, LocalDateTime deadline, HomeworkRepository repo) {
        Homework h = new Homework();
        h.setClassInfo(classInfo);
        h.setTitle(title);
        h.setDescription(desc);
        h.setSubject(subject);
        h.setDeadline(deadline);
        return repo.save(h);
    }

    private void createNotification(String title, String content, String type, User creator, NotificationRepository repo) {
        Notification n = new Notification();
        n.setTitle(title);
        n.setContent(content);
        n.setType(type);
        n.setCreator(creator);
        repo.save(n);
    }

    private void createCommittee(ClassInfo classInfo, User student, String pos, String resp, String contact, ClassCommitteeRepository repo) {
        ClassCommittee c = new ClassCommittee();
        c.setClassInfo(classInfo);
        c.setStudent(student);
        c.setPosition(pos);
        c.setResponsibilities(resp);
        c.setContactInfo(contact);
        repo.save(c);
    }
}
