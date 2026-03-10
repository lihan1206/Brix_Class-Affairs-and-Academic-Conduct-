package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.Transaction;
import com.example.schoolsystem.entity.TransactionReadStatus;
import com.example.schoolsystem.entity.User;
import com.example.schoolsystem.repository.TransactionReadStatusRepository;
import com.example.schoolsystem.repository.TransactionRepository;
import com.example.schoolsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionReadStatusRepository readStatusRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id).orElse(null);
    }

    @Transactional
    public Transaction createTransaction(Transaction transaction) {
        Transaction saved = transactionRepository.save(transaction);
        // Initialize read status for targets
        initializeReadStatus(saved);
        return saved;
    }

    private void initializeReadStatus(Transaction transaction) {
        List<User> targets;
        switch (transaction.getTargetType()) {
            case CLASS:
                Long classId = Long.parseLong(transaction.getTargetIds());
                targets = userRepository.findAll().stream()
                        .filter(u -> u.getClassInfo() != null && u.getClassInfo().getId().equals(classId))
                        .collect(Collectors.toList());
                break;
            case ROLE:
                String role = transaction.getTargetIds();
                targets = userRepository.findAll().stream()
                        .filter(u -> u.getRole().name().equals(role))
                        .collect(Collectors.toList());
                break;
            case SPECIFIC_USERS:
                String[] userIds = transaction.getTargetIds().split(",");
                targets = userRepository.findAll().stream()
                        .filter(u -> {
                            for (String id : userIds) {
                                if (u.getId().toString().equals(id.trim())) return true;
                            }
                            return false;
                        })
                        .collect(Collectors.toList());
                break;
            case ALL:
            default:
                targets = userRepository.findAll();
                break;
        }

        for (User user : targets) {
            TransactionReadStatus status = new TransactionReadStatus();
            status.setTransaction(transaction);
            status.setUser(user);
            status.setIsRead(false);
            readStatusRepository.save(status);
        }
    }

    @Transactional
    public void markAsRead(Long transactionId, Long userId) {
        Transaction transaction = transactionRepository.findById(transactionId).orElse(null);
        User user = userRepository.findById(userId).orElse(null);
        if (transaction != null && user != null) {
            readStatusRepository.findByTransactionAndUser(transaction, user)
                    .ifPresent(status -> {
                        status.setIsRead(true);
                        status.setReadAt(LocalDateTime.now());
                        readStatusRepository.save(status);
                    });
        }
    }

    public Map<String, Object> getReadStats(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId).orElse(null);
        if (transaction == null) return null;

        List<TransactionReadStatus> allStatuses = readStatusRepository.findByTransaction(transaction);
        long total = allStatuses.size();
        long readCount = allStatuses.stream().filter(TransactionReadStatus::getIsRead).count();

        return Map.of(
                "total", total,
                "readCount", readCount,
                "readRate", total > 0 ? (double) readCount / total : 0,
                "details", allStatuses.stream().map(s -> Map.of(
                        "username", s.getUser().getFullName(),
                        "isRead", s.getIsRead(),
                        "readAt", s.getReadAt() != null ? s.getReadAt() : ""
                )).collect(Collectors.toList())
        );
    }

    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }

    public void updateImportance(Long id, boolean isImportant) {
        Transaction transaction = transactionRepository.findById(id).orElseThrow(() -> new RuntimeException("Transaction not found"));
        transaction.setIsImportant(isImportant);
        transactionRepository.save(transaction);
    }

    public void repush(Long id) {
        Transaction transaction = transactionRepository.findById(id).orElseThrow(() -> new RuntimeException("Transaction not found"));
        transaction.setCreatedAt(LocalDateTime.now());
        // Reset read status? Optional, but let's keep it simple for now.
        transactionRepository.save(transaction);
    }
}
