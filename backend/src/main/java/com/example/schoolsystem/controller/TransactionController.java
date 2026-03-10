package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.Transaction;
import com.example.schoolsystem.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @GetMapping
    public List<Transaction> getAllTransactions() {
        return transactionService.getAllTransactions();
    }

    @GetMapping("/{id}")
    public Transaction getTransactionById(@PathVariable Long id) {
        return transactionService.getTransactionById(id);
    }

    @PostMapping
    public Transaction createTransaction(@RequestBody Transaction transaction) {
        return transactionService.createTransaction(transaction);
    }

    @PutMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id, @RequestParam Long userId, jakarta.servlet.http.HttpServletRequest request) {
        com.example.schoolsystem.entity.User user = (com.example.schoolsystem.entity.User) request.getAttribute("currentUser");
        if (user != null && user.getRole() == com.example.schoolsystem.entity.Role.STUDENT) {
            userId = user.getId();
        }
        transactionService.markAsRead(id, userId);
    }

    @GetMapping("/{id}/stats")
    public Map<String, Object> getReadStats(@PathVariable Long id) {
        return transactionService.getReadStats(id);
    }

    @DeleteMapping("/{id}")
    public void deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
    }

    @PutMapping("/{id}/importance")
    public void updateImportance(@PathVariable Long id, @RequestParam boolean isImportant) {
        transactionService.updateImportance(id, isImportant);
    }

    @PostMapping("/{id}/repush")
    public void repush(@PathVariable Long id) {
        transactionService.repush(id);
    }
}
