package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.Semester;
import com.example.schoolsystem.service.SemesterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/semesters")
public class SemesterController {

    @Autowired
    private SemesterService semesterService;

    @GetMapping
    public List<Semester> getAllSemesters() {
        return semesterService.getAllSemesters();
    }

    @PostMapping
    public Semester saveSemester(@RequestBody Semester semester) {
        return semesterService.saveSemester(semester);
    }

    @DeleteMapping("/{id}")
    public void deleteSemester(@PathVariable Long id) {
        semesterService.deleteSemester(id);
    }

    @DeleteMapping("/batch")
    public void deleteBatch(@RequestBody List<Long> ids) {
        semesterService.deleteBatch(ids);
    }
}
