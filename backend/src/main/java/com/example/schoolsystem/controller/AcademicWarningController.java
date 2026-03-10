package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.AcademicWarning;
import com.example.schoolsystem.service.AcademicWarningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/academic-warnings")
public class AcademicWarningController {

    @Autowired
    private AcademicWarningService warningService;

    @GetMapping
    public List<AcademicWarning> getAllWarnings(jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            throw new RuntimeException("Access denied");
        }
        return warningService.getAllWarnings();
    }

    @GetMapping("/student/{studentId}")
    public List<AcademicWarning> getStudentWarnings(@PathVariable Long studentId, jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            if (!user.getId().equals(studentId)) {
                throw new RuntimeException("Access denied");
            }
        }
        return warningService.getStudentWarnings(studentId);
    }

    @PostMapping("/generate")
    public void generateWarnings() {
        warningService.generateWarnings();
    }

    @PutMapping("/{id}/status")
    public AcademicWarning updateStatus(@PathVariable Long id, @RequestBody Map<String, String> statusMap) {
        AcademicWarning.WarningStatus status = AcademicWarning.WarningStatus.valueOf(statusMap.get("status"));
        return warningService.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public void deleteWarning(@PathVariable Long id) {
        warningService.deleteWarning(id);
    }

    @DeleteMapping("/batch")
    public void deleteBatch(@RequestBody List<Long> ids) {
        warningService.deleteBatch(ids);
    }

    @GetMapping("/export")
    public void exportWarnings(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = java.net.URLEncoder.encode("学业预警", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        List<AcademicWarning> warnings = warningService.getAllWarnings();
        List<com.example.schoolsystem.dto.AcademicWarningExcelDTO> dtos = warnings.stream().map(w -> {
            com.example.schoolsystem.dto.AcademicWarningExcelDTO dto = new com.example.schoolsystem.dto.AcademicWarningExcelDTO();
            dto.setStudentName(w.getStudent().getFullName());
            dto.setRuleType(w.getWarningRule().getRuleType());
            dto.setLevel(w.getWarningRule().getLevel());
            dto.setWarningDate(w.getWarningDate().toString());
            dto.setReason(w.getReason());
            dto.setStatus(w.getStatus().toString());
            return dto;
        }).collect(java.util.stream.Collectors.toList());

        com.alibaba.excel.EasyExcel.write(response.getOutputStream(), com.example.schoolsystem.dto.AcademicWarningExcelDTO.class).sheet("学业预警").doWrite(dtos);
    }
}
