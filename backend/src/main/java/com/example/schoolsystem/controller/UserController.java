package com.example.schoolsystem.controller;

import com.example.schoolsystem.dto.LoginRequest;
import com.example.schoolsystem.entity.User;
import com.example.schoolsystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }

    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody LoginRequest request) {
        User user = userService.login(request);
        if (user != null) {
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.status(401).build();
    }

    @GetMapping
    public List<User> getAllUsers(jakarta.servlet.http.HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
             throw new RuntimeException("Access denied");
        }
        return userService.getAllUsers();
    }
    
    @GetMapping("/class/{classId}")
    public List<User> getUsersByClass(@PathVariable Long classId, jakarta.servlet.http.HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            // Students can only view their own class
            if (user.getClassInfo() == null || !user.getClassInfo().getId().equals(classId)) {
                throw new RuntimeException("Access denied");
            }
        }
        return userService.getUsersByClass(classId);
    }

    @PostMapping
    public User createUser(@RequestBody User user) {
        return userService.createUser(user);
    }

    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    @DeleteMapping("/batch")
    public void batchDelete(@RequestBody List<Long> ids) {
        userService.batchDelete(ids);
    }

    @PutMapping("/{id}/status")
    public void updateUserStatus(@PathVariable Long id, @RequestParam boolean active) {
        userService.updateUserStatus(id, active);
    }

    @PostMapping("/{id}/reset-password")
    public void resetPassword(@PathVariable Long id) {
        userService.resetPassword(id, "123456");
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<?> changePassword(@PathVariable Long id, @RequestBody java.util.Map<String, String> passwordMap) {
        String oldPassword = passwordMap.get("oldPassword");
        String newPassword = passwordMap.get("newPassword");
        if (userService.changePassword(id, oldPassword, newPassword)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().body("Incorrect old password");
    }

    @GetMapping("/class/{classId}/export")
    public void exportUsersByClass(@PathVariable Long classId, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = java.net.URLEncoder.encode("班级通讯录", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        List<User> users = userService.getUsersByClass(classId);
        List<com.example.schoolsystem.dto.UserExcelDTO> dtos = users.stream().map(u -> {
            com.example.schoolsystem.dto.UserExcelDTO dto = new com.example.schoolsystem.dto.UserExcelDTO();
            dto.setFullName(u.getFullName());
            dto.setStudentId(u.getStudentId());
            dto.setPhoneNumber(u.getPhoneNumber());
            dto.setEmail(u.getEmail());
            dto.setDormitory(u.getDormitory());
            dto.setParentPhone(u.getParentPhone());
            return dto;
        }).collect(java.util.stream.Collectors.toList());

        com.alibaba.excel.EasyExcel.write(response.getOutputStream(), com.example.schoolsystem.dto.UserExcelDTO.class).sheet("通讯录").doWrite(dtos);
    }

    @PostMapping("/import")
    public org.springframework.http.ResponseEntity<java.util.Map<String, Object>> importExcel(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) throws java.io.IOException {
        com.alibaba.excel.EasyExcel.read(file.getInputStream(), com.example.schoolsystem.dto.UserExcelDTO.class, new com.alibaba.excel.read.listener.PageReadListener<com.example.schoolsystem.dto.UserExcelDTO>(dataList -> {
            userService.saveBatch(dataList);
        })).sheet().doRead();
        return org.springframework.http.ResponseEntity.ok(java.util.Collections.singletonMap("success", true));
    }

    @GetMapping("/export")
    public void exportAllUsers(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = java.net.URLEncoder.encode("用户信息", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        List<User> users = userService.getAllUsers();
        List<com.example.schoolsystem.dto.UserExcelDTO> dtos = users.stream().map(u -> {
            com.example.schoolsystem.dto.UserExcelDTO dto = new com.example.schoolsystem.dto.UserExcelDTO();
            dto.setFullName(u.getFullName());
            dto.setStudentId(u.getStudentId());
            dto.setTeacherId(u.getTeacherId());
            dto.setPhoneNumber(u.getPhoneNumber());
            dto.setEmail(u.getEmail());
            dto.setDormitory(u.getDormitory());
            dto.setParentPhone(u.getParentPhone());
            return dto;
        }).collect(java.util.stream.Collectors.toList());

        com.alibaba.excel.EasyExcel.write(response.getOutputStream(), com.example.schoolsystem.dto.UserExcelDTO.class).sheet("用户信息").doWrite(dtos);
    }
}
