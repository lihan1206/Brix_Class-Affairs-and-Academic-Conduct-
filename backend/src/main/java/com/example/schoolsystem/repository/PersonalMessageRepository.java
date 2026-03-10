package com.example.schoolsystem.repository;

import com.example.schoolsystem.entity.PersonalMessage;
import com.example.schoolsystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PersonalMessageRepository extends JpaRepository<PersonalMessage, Long> {
    List<PersonalMessage> findByReceiverOrderByCreatedAtDesc(User receiver);
    long countByReceiverAndIsReadFalse(User receiver);
}
