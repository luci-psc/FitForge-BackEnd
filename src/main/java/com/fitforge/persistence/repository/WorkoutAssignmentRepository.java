package com.fitforge.persistence.repository;

import com.fitforge.persistence.WorkoutAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface WorkoutAssignmentRepository extends JpaRepository<WorkoutAssignmentEntity, Long> {

    List<WorkoutAssignmentEntity> findByClientId(Long clientId);

    List<WorkoutAssignmentEntity> findByAssignedById(Long coachId);

    List<WorkoutAssignmentEntity> findByClientIdAndCompletedFalse(Long clientId);

    List<WorkoutAssignmentEntity> findByCompletedFalseAndDueDateBefore(LocalDate date);
}