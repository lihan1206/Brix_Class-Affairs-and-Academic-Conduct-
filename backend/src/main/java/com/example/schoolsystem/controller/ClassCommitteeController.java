package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.ClassCommittee;
import com.example.schoolsystem.entity.Role;
import com.example.schoolsystem.entity.User;
import com.example.schoolsystem.service.ClassCommitteeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/class-committees")
public class ClassCommitteeController {

    @Autowired
    private ClassCommitteeService classCommitteeService;

    @GetMapping("/class/{classId}")
    public List<ClassCommittee> getByClassId(@PathVariable Long classId, HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == Role.STUDENT) {
            if (user.getClassInfo() == null || !user.getClassInfo().getId().equals(classId)) {
                throw new RuntimeException("Access denied");
            }
        }
        return classCommitteeService.findByClassId(classId);
    }

    @PostMapping
    public ClassCommittee create(@RequestBody ClassCommittee classCommittee, HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == Role.STUDENT) {
            throw new RuntimeException("Access denied");
        }
        return classCommitteeService.save(classCommittee);
    }

    @PutMapping("/{id}")
    public ClassCommittee update(@PathVariable Long id, @RequestBody ClassCommittee classCommittee, HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == Role.STUDENT) {
            throw new RuntimeException("Access denied");
        }
        classCommittee.setId(id);
        return classCommitteeService.save(classCommittee);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == Role.STUDENT) {
            throw new RuntimeException("Access denied");
        }
        classCommitteeService.delete(id);
    }
}
