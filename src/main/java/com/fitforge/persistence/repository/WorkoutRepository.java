package com.fitforge.persistence.repository;

import com.fitforge.persistence.WorkoutEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutRepository extends JpaRepository<WorkoutEntity, Long> {

    List<WorkoutEntity> findByAuthorId(Long authorId);
}