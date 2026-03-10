package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.PersonalMessage;
import com.example.schoolsystem.entity.User;
import com.example.schoolsystem.repository.PersonalMessageRepository;
import com.example.schoolsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PersonalMessageService {

    @Autowired
    private PersonalMessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    public List<PersonalMessage> getMessagesForUser(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return List.of();
        return messageRepository.findByReceiverOrderByCreatedAtDesc(user);
    }

    public long getUnreadCount(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return 0;
        return messageRepository.countByReceiverAndIsReadFalse(user);
    }

    @Transactional
    public void markAsRead(Long messageId) {
        messageRepository.findById(messageId).ifPresent(m -> {
            m.setIsRead(true);
            messageRepository.save(m);
        });
    }

    @Transactional
    public PersonalMessage sendSystemMessage(Long receiverId, String title, String content, String type) {
        User receiver = userRepository.findById(receiverId).orElse(null);
        if (receiver == null) return null;

        PersonalMessage message = new PersonalMessage();
        message.setReceiver(receiver);
        message.setSender(null); // System
        message.setTitle(title);
        message.setContent(content);
        message.setType(type);
        return messageRepository.save(message);
    }

    public void deleteMessage(Long id) {
        messageRepository.deleteById(id);
    }
}
