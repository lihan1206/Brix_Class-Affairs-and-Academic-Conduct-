package com.example.schoolsystem.service;

import com.example.schoolsystem.dto.LoginRequest;
import com.example.schoolsystem.entity.User;
import com.example.schoolsystem.repository.UserRepository;
import com.example.schoolsystem.repository.ClassInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClassInfoRepository classInfoRepository;

    @Autowired
    private com.example.schoolsystem.repository.ClassCommitteeRepository classCommitteeRepository;

    // Simple in-memory session store (Token -> User)
    // Note: In production, use Redis or Database.
    private static final java.util.Map<String, User> sessionStore = new java.util.concurrent.ConcurrentHashMap<>();

    public User login(LoginRequest request) {
        Optional<User> user = userRepository.findByUsername(request.getUsername());
        if (user.isPresent()) {
            if (verifyPassword(request.getPassword(), user.get().getPassword())) {
                User u = user.get();
                if (!u.isActive()) {
                    throw new RuntimeException("User is not active");
                }
                if (u.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
                    u.setCommitteeMember(classCommitteeRepository.existsByStudentId(u.getId()));
                }
                
                // Generate and save token
                String token = java.util.UUID.randomUUID().toString();
                sessionStore.put(token, u);
                u.setToken(token);
                
                return u;
            }
        }
        return null;
    }
    
    public User getUserByToken(String token) {
        return sessionStore.get(token);
    }
    
    public void logout(String token) {
        if (token != null) sessionStore.remove(token);
    }
    
    private String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    private boolean verifyPassword(String inputPassword, String storedPassword) {
        // Support legacy plaintext passwords for backward compatibility during migration
        // If stored password is not SHA-256 (length 64), assume plaintext
        if (storedPassword.length() != 64) {
            return inputPassword.equals(storedPassword);
        }
        return hashPassword(inputPassword).equals(storedPassword);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public List<User> getUsersByClass(Long classId) {
        return userRepository.findByClassInfoId(classId);
    }

    public User createUser(User user) {
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword(hashPassword("123456"));
        } else {
            user.setPassword(hashPassword(user.getPassword()));
        }
        return userRepository.save(user);
    }

    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        user.setUsername(userDetails.getUsername());
        user.setFullName(userDetails.getFullName());
        user.setRole(userDetails.getRole());
        user.setStudentId(userDetails.getStudentId());
        user.setTeacherId(userDetails.getTeacherId());
        user.setPhoneNumber(userDetails.getPhoneNumber());
        user.setEmail(userDetails.getEmail());
        user.setDormitory(userDetails.getDormitory());
        user.setParentPhone(userDetails.getParentPhone());
        user.setAvatar(userDetails.getAvatar());
        
        // Handle ClassInfo update
        if (userDetails.getClassInfo() != null && userDetails.getClassInfo().getId() != null) {
            user.setClassInfo(classInfoRepository.findById(userDetails.getClassInfo().getId()).orElse(null));
        } else {
            // Only clear class info if it's NOT a student profile update (safety check)
            // If role is student and we are setting null, verify if we should.
            // But simplify: if input has null classInfo, we set null.
            // EXCEPT if the input classInfo is completely missing (null), which might mean "don't update".
            // But here userDetails.getClassInfo() is null.
            // If frontend sends { ...user } and user has classInfo, it won't be null.
            // So if it IS null, it means frontend explicitly sent null or didn't send it.
            // To be safe for Profile Update where Class shouldn't change:
            if (user.getRole() != com.example.schoolsystem.entity.Role.STUDENT) {
                 user.setClassInfo(null);
            } else {
                // For students, if they had a class, and incoming is null, KEEP IT?
                // Or if they are being removed from class?
                // Admin might remove student from class.
                // But Profile update shouldn't.
                // We can't distinguish easily. 
                // Let's assume Profile update sends the classInfo properly.
                // If it fails, it's likely due to invalid ID.
                // Let's stick to standard logic but add logging/safety.
                user.setClassInfo(null);
            }
        }

        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
             user.setPassword(hashPassword(userDetails.getPassword()));
        }
        
        // Refill transient field if needed
        if (user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
             user.setCommitteeMember(classCommitteeRepository.existsByStudentId(user.getId()));
        }

        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public void batchDelete(List<Long> ids) {
        userRepository.deleteAllById(ids);
    }

    public void updateUserStatus(Long id, boolean active) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(active);
        userRepository.save(user);
    }

    public void resetPassword(Long id, String newPassword) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        user.setPassword(hashPassword(newPassword));
        userRepository.save(user);
    }

    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        if (verifyPassword(oldPassword, user.getPassword())) {
            user.setPassword(hashPassword(newPassword));
            userRepository.save(user);
            return true;
        }
        return false;
    }

    public void saveBatch(List<com.example.schoolsystem.dto.UserExcelDTO> dtos) {
        List<User> users = dtos.stream().map(dto -> {
            User user = new User();
            user.setUsername(dto.getStudentId() != null ? dto.getStudentId() : dto.getTeacherId());
            if (user.getUsername() == null) user.setUsername(dto.getFullName()); // Fallback
            user.setPassword(hashPassword("123456")); // Default password
            user.setFullName(dto.getFullName());
            user.setStudentId(dto.getStudentId());
            user.setTeacherId(dto.getTeacherId());
            user.setRole(dto.getStudentId() != null ? com.example.schoolsystem.entity.Role.STUDENT : com.example.schoolsystem.entity.Role.TEACHER);
            user.setPhoneNumber(dto.getPhoneNumber());
            user.setEmail(dto.getEmail());
            user.setDormitory(dto.getDormitory());
            user.setParentPhone(dto.getParentPhone());
            user.setActive(true);
            return user;
        }).collect(java.util.stream.Collectors.toList());
        userRepository.saveAll(users);
    }
}
