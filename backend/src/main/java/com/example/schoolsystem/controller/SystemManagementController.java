package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.Role;
import com.example.schoolsystem.entity.SystemConfig;
import com.example.schoolsystem.entity.SystemLog;
import com.example.schoolsystem.entity.User;
import com.example.schoolsystem.service.SystemManagementService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
public class SystemManagementController {

    @Autowired
    private SystemManagementService systemService;

    // --- Config ---
    @GetMapping("/configs")
    public List<SystemConfig> getAllConfigs(HttpServletRequest request) {
        checkAdmin(request);
        return systemService.getAllConfigs();
    }

    @PostMapping("/configs")
    public ResponseEntity<?> updateConfigs(@RequestBody Map<String, String> configs, HttpServletRequest request) {
        checkAdmin(request);
        configs.forEach((key, value) -> systemService.setConfig(key, value, null));
        return ResponseEntity.ok().build();
    }

    // --- Logs ---
    @GetMapping("/logs")
    public Page<SystemLog> getLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        checkAdmin(request);
        return systemService.getLogs(username, start, end, PageRequest.of(page, size, Sort.by("createTime").descending()));
    }

    // --- Backup ---
    @PostMapping("/backup")
    public Map<String, String> backup(HttpServletRequest request) {
        checkAdmin(request);
        String filename = systemService.backup();
        return Map.of("filename", filename, "status", "SUCCESS");
    }

    private void checkAdmin(HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user == null || user.getRole() != Role.ADMIN) {
            throw new RuntimeException("Access denied");
        }
    }
}
