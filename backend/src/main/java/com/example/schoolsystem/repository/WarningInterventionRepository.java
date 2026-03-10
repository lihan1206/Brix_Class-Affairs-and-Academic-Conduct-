package com.example.schoolsystem.repository;

import com.example.schoolsystem.entity.WarningIntervention;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WarningInterventionRepository extends JpaRepository<WarningIntervention, Long> {
    List<WarningIntervention> findByWarningId(Long warningId);
}
