package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.ClassInfo;
import com.example.schoolsystem.service.ClassInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
public class ClassInfoController {

    @Autowired
    private ClassInfoService classInfoService;

    @GetMapping
    public List<ClassInfo> getAllClasses() {
        return classInfoService.getAllClasses();
    }

    @GetMapping("/{id}")
    public ClassInfo getClassById(@PathVariable Long id) {
        return classInfoService.getClassById(id);
    }

    @PostMapping
    public ClassInfo createClass(@RequestBody ClassInfo classInfo) {
        return classInfoService.createClass(classInfo);
    }

    @PutMapping("/{id}")
    public ClassInfo updateClass(@PathVariable Long id, @RequestBody ClassInfo classInfo) {
        return classInfoService.updateClass(id, classInfo);
    }

    @DeleteMapping("/{id}")
    public void deleteClass(@PathVariable Long id) {
        classInfoService.deleteClass(id);
    }

    @DeleteMapping("/batch")
    public void deleteBatch(@RequestBody List<Long> ids) {
        classInfoService.batchDelete(ids);
    }

    @PostMapping("/import")
    public org.springframework.http.ResponseEntity<java.util.Map<String, Object>> importExcel(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) throws java.io.IOException {
        com.alibaba.excel.EasyExcel.read(file.getInputStream(), com.example.schoolsystem.dto.ClassInfoExcelDTO.class, new com.alibaba.excel.read.listener.PageReadListener<com.example.schoolsystem.dto.ClassInfoExcelDTO>(dataList -> {
            classInfoService.saveBatch(dataList);
        })).sheet().doRead();
        return org.springframework.http.ResponseEntity.ok(java.util.Collections.singletonMap("success", true));
    }

    @GetMapping("/export")
    public void exportExcel(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = java.net.URLEncoder.encode("班级信息", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        
        List<ClassInfo> list = classInfoService.getAllClasses();
        List<com.example.schoolsystem.dto.ClassInfoExcelDTO> dtos = list.stream().map(c -> {
            com.example.schoolsystem.dto.ClassInfoExcelDTO dto = new com.example.schoolsystem.dto.ClassInfoExcelDTO();
            dto.setClassName(c.getClassName());
            dto.setMajor(c.getMajor());
            dto.setGradeLevel(c.getGradeLevel());
            dto.setEnrollmentYear(c.getEnrollmentYear());
            return dto;
        }).collect(java.util.stream.Collectors.toList());

        com.alibaba.excel.EasyExcel.write(response.getOutputStream(), com.example.schoolsystem.dto.ClassInfoExcelDTO.class).sheet("班级信息").doWrite(dtos);
    }
}
