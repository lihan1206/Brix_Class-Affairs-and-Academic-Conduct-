package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.SystemConfig;
import com.example.schoolsystem.entity.SystemLog;
import com.example.schoolsystem.repository.SystemConfigRepository;
import com.example.schoolsystem.repository.SystemLogRepository;
import com.example.schoolsystem.repository.SemesterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SystemManagementService {

    @Autowired
    private SystemConfigRepository configRepository;

    @Autowired
    private SystemLogRepository logRepository;

    @Autowired
    private SemesterRepository semesterRepository;

    // --- Config ---
    public String getConfig(String key, String defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(SystemConfig::getConfigValue)
                .orElse(defaultValue);
    }

    @Transactional
    public void setConfig(String key, String value, String description) {
        SystemConfig config = configRepository.findByConfigKey(key)
                .orElse(new SystemConfig());
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setDescription(description);
        config.setUpdateTime(LocalDateTime.now());
        configRepository.save(config);

        // Special handling for current semester
        if ("currentSemester".equals(key)) {
            semesterRepository.findAll().forEach(s -> {
                boolean isThisOne = s.getName().equals(value);
                if (s.getIsCurrent() != isThisOne) {
                    s.setIsCurrent(isThisOne);
                    semesterRepository.save(s);
                }
            });
        }
    }

    public List<SystemConfig> getAllConfigs() {
        return configRepository.findAll();
    }

    // --- Logs ---
    public void log(String username, String operation, String method, String params, String ip, String status, String error, Long executionTime) {
        SystemLog log = new SystemLog();
        log.setUsername(username);
        log.setOperation(operation);
        log.setMethod(method);
        log.setParams(params);
        log.setIp(ip);
        log.setStatus(status);
        log.setError(error);
        log.setExecutionTime(executionTime);
        log.setCreateTime(LocalDateTime.now());
        logRepository.save(log);
    }

    public Page<SystemLog> getLogs(String username, LocalDateTime start, LocalDateTime end, Pageable pageable) {
        if (start == null) start = LocalDateTime.now().minusDays(30);
        if (end == null) end = LocalDateTime.now();
        
        if (username != null && !username.isEmpty()) {
            return logRepository.findByUsernameContainingAndCreateTimeBetween(username, start, end, pageable);
        }
        return logRepository.findByCreateTimeBetween(start, end, pageable);
    }

    // --- Backup (Mock) ---
    public String backup() {
        // In a real scenario, this would trigger a mysqldump or similar
        return "backup_" + LocalDateTime.now().toString().replaceAll("[:.-]", "") + ".sql";
    }
}
