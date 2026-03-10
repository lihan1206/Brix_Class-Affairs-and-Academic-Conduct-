package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.PersonalMessage;
import com.example.schoolsystem.service.PersonalMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class PersonalMessageController {

    @Autowired
    private PersonalMessageService messageService;

    @GetMapping("/user/{userId}")
    public List<PersonalMessage> getMessages(@PathVariable Long userId, jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            if (!user.getId().equals(userId)) {
                throw new RuntimeException("Access denied");
            }
        }
        return messageService.getMessagesForUser(userId);
    }

    @GetMapping("/user/{userId}/unread-count")
    public long getUnreadCount(@PathVariable Long userId, jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            if (!user.getId().equals(userId)) {
                throw new RuntimeException("Access denied");
            }
        }
        return messageService.getUnreadCount(userId);
    }

    @PutMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
    }

    @DeleteMapping("/{id}")
    public void deleteMessage(@PathVariable Long id) {
        messageService.deleteMessage(id);
    }
}
