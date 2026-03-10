package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.ClassMeeting;
import com.example.schoolsystem.entity.Role;
import com.example.schoolsystem.entity.User;
import com.example.schoolsystem.service.ClassMeetingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/class-meetings")
public class ClassMeetingController {

    @Autowired
    private ClassMeetingService classMeetingService;

    @GetMapping("/class/{classId}")
    public List<ClassMeeting> getByClassId(@PathVariable Long classId, HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == Role.STUDENT) {
            if (user.getClassInfo() == null || !user.getClassInfo().getId().equals(classId)) {
                throw new RuntimeException("Access denied");
            }
        }
        return classMeetingService.findByClassId(classId);
    }

    @PostMapping
    public ClassMeeting create(@RequestBody ClassMeeting classMeeting, HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == Role.STUDENT) {
            throw new RuntimeException("Access denied");
        }
        return classMeetingService.save(classMeeting);
    }

    @PutMapping("/{id}")
    public ClassMeeting update(@PathVariable Long id, @RequestBody ClassMeeting classMeeting, HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == Role.STUDENT) {
            throw new RuntimeException("Access denied");
        }
        classMeeting.setId(id);
        return classMeetingService.save(classMeeting);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == Role.STUDENT) {
            throw new RuntimeException("Access denied");
        }
        classMeetingService.delete(id);
    }
}
