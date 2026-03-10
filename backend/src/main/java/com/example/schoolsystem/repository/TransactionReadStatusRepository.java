package com.example.schoolsystem.repository;

import com.example.schoolsystem.entity.Transaction;
import com.example.schoolsystem.entity.TransactionReadStatus;
import com.example.schoolsystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionReadStatusRepository extends JpaRepository<TransactionReadStatus, Long> {
    Optional<TransactionReadStatus> findByTransactionAndUser(Transaction transaction, User user);
    List<TransactionReadStatus> findByTransaction(Transaction transaction);
    List<TransactionReadStatus> findByUser(User user);
    long countByTransactionAndIsReadTrue(Transaction transaction);
}
