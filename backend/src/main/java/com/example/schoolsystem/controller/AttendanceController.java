package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.Attendance;
import com.example.schoolsystem.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping
    public List<Attendance> getAllAttendance(jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            throw new RuntimeException("Access denied");
        }
        return attendanceService.getAllAttendance();
    }

    @GetMapping("/student/{studentId}")
    public List<Attendance> getStudentAttendance(@PathVariable Long studentId, jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            if (!user.getId().equals(studentId)) {
                throw new RuntimeException("Access denied");
            }
        }
        return attendanceService.getStudentAttendance(studentId);
    }

    @PostMapping
    public Attendance createAttendance(@RequestBody Attendance attendance) {
        return attendanceService.createAttendance(attendance);
    }

    @GetMapping("/trend")
    public Map<String, Object> getAttendanceTrend(@RequestParam(defaultValue = "7") int days) {
        return attendanceService.getAttendanceTrend(days);
    }
}
