package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.Grade;
import com.example.schoolsystem.service.GradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    @Autowired
    private GradeService gradeService;

    @GetMapping
    public List<Grade> getGrades(@RequestParam(required = false) String subject, @RequestParam(required = false) String semester, jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            // For students, we must filter by their ID.
            // But wait, the service method getGradesByFilter(subject, semester) doesn't support filtering by studentId!
            // We need to implement a new service method or filter the results here.
            // Filtering here is easier for now but less efficient. 
            // Better to update service. Let's assume we update service or filter here.
            // Given I can't easily see Service code right now without reading it, I'll filter here for safety.
            List<Grade> allGrades = gradeService.getGradesByFilter(subject, semester);
            return allGrades.stream()
                .filter(g -> g.getStudent().getId().equals(user.getId()))
                .collect(java.util.stream.Collectors.toList());
        }
        return gradeService.getGradesByFilter(subject, semester);
    }

    @PutMapping("/{id}")
    public Grade updateGrade(@PathVariable Long id, @RequestBody Grade grade) {
        return gradeService.updateGrade(id, grade);
    }

    @PostMapping("/import")
    public void importExcel(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) throws java.io.IOException {
        com.alibaba.excel.EasyExcel.read(file.getInputStream(), com.example.schoolsystem.dto.GradeExcelDTO.class, new com.alibaba.excel.read.listener.PageReadListener<com.example.schoolsystem.dto.GradeExcelDTO>(dataList -> {
            gradeService.saveBatch(dataList);
        })).sheet().doRead();
    }

    @GetMapping("/export")
    public void exportExcel(jakarta.servlet.http.HttpServletResponse response, @RequestParam(required = false) String subject, @RequestParam(required = false) String semester, jakarta.servlet.http.HttpServletRequest request) throws java.io.IOException {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
             throw new RuntimeException("Access denied");
        }
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = java.net.URLEncoder.encode("成绩信息", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        List<Grade> list = gradeService.getGradesByFilter(subject, semester);
        List<com.example.schoolsystem.dto.GradeExcelDTO> dtos = list.stream().map(g -> {
            com.example.schoolsystem.dto.GradeExcelDTO dto = new com.example.schoolsystem.dto.GradeExcelDTO();
            dto.setFullName(g.getStudent().getFullName());
            dto.setStudentId(g.getStudent().getStudentId());
            dto.setSubject(g.getSubject());
            dto.setSemester(g.getSemester());
            dto.setRegularScore(g.getRegularScore());
            dto.setMidtermScore(g.getMidtermScore());
            dto.setFinalScore(g.getFinalScore());
            return dto;
        }).collect(java.util.stream.Collectors.toList());

        com.alibaba.excel.EasyExcel.write(response.getOutputStream(), com.example.schoolsystem.dto.GradeExcelDTO.class).sheet("成绩信息").doWrite(dtos);
    }

    @GetMapping("/analysis/warnings")
    public List<Grade> getAcademicWarnings(jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
             throw new RuntimeException("Access denied");
        }
        return gradeService.getAcademicWarnings();
    }

    @GetMapping("/distribution")
    public List<Map<String, Object>> getDistribution() {
        return gradeService.getGradeDistribution();
    }
}
