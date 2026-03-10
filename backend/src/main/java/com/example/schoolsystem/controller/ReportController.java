package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.Role;
import com.example.schoolsystem.entity.User;
import com.example.schoolsystem.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/academic")
    public Map<String, Object> getAcademicReport(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) Long classId,
            HttpServletRequest request) {
        checkPermission(request);
        return reportService.getAcademicReport(startDate, endDate, classId);
    }

    @GetMapping("/affairs")
    public Map<String, Object> getAffairsReport(
            @RequestParam String startDate,
            @RequestParam String endDate,
            HttpServletRequest request) {
        checkPermission(request);
        return reportService.getAffairsReport(startDate, endDate);
    }

    @GetMapping("/comprehensive")
    public Map<String, Object> getComprehensiveReport(
            @RequestParam String startDate,
            @RequestParam String endDate,
            HttpServletRequest request) {
        checkPermission(request);
        return reportService.getComprehensiveReport(startDate, endDate);
    }

    @GetMapping("/export")
    public void exportExcel(jakarta.servlet.http.HttpServletResponse response, 
                          @RequestParam String startDate,
                          @RequestParam String endDate,
                          @RequestParam String type,
                          @RequestParam(required = false) Long classId,
                          HttpServletRequest request) throws java.io.IOException {
        checkPermission(request);
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = java.net.URLEncoder.encode("报表数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        java.util.List<com.example.schoolsystem.dto.ReportExportDTO> list = new java.util.ArrayList<>();
        
        Map<String, Object> data;
        if ("ACADEMIC".equals(type)) {
             data = reportService.getAcademicReport(startDate, endDate, classId);
             addReportItem(list, "出勤率", String.valueOf(data.get("attendanceRate")));
             addReportItem(list, "作业完成率", String.valueOf(data.get("homeworkCompletionRate")));
             addReportItem(list, "平均分", String.valueOf(data.get("averageScore")));
        } else if ("AFFAIRS".equals(type)) {
             data = reportService.getAffairsReport(startDate, endDate);
             addReportItem(list, "平均阅读率", String.valueOf(data.get("averageReadRate")));
             addReportItem(list, "平均处理率", String.valueOf(data.get("averageHandleRate")));
        } else {
             Map<String, Object> compData = reportService.getComprehensiveReport(startDate, endDate);
             Map<String, Object> academic = (Map<String, Object>) compData.get("academic");
             Map<String, Object> affairs = (Map<String, Object>) compData.get("affairs");
             addReportItem(list, "【学风】出勤率", String.valueOf(academic.get("attendanceRate")));
             addReportItem(list, "【学风】作业完成率", String.valueOf(academic.get("homeworkCompletionRate")));
             addReportItem(list, "【事务】平均阅读率", String.valueOf(affairs.get("averageReadRate")));
        }

        com.alibaba.excel.EasyExcel.write(response.getOutputStream(), com.example.schoolsystem.dto.ReportExportDTO.class).sheet("报表").doWrite(list);
    }
    
    private void addReportItem(java.util.List<com.example.schoolsystem.dto.ReportExportDTO> list, String item, String value) {
        com.example.schoolsystem.dto.ReportExportDTO dto = new com.example.schoolsystem.dto.ReportExportDTO();
        dto.setItem(item);
        dto.setValue(value);
        list.add(dto);
    }

    private void checkPermission(HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == Role.STUDENT) {
            throw new RuntimeException("Access denied");
        }
    }
}
