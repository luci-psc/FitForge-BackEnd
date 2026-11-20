package com.fitforge.persistence.repository;

import com.fitforge.persistence.WorkoutEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutRepository extends JpaRepository<WorkoutEntity, Long> {

    List<WorkoutEntity> findByAuthorId(Long authorId);
    //JOOQ - look into
    //repository is strongly dependant to this, why?
    //look into changing it as everything will be related it. needs to be based on abstractions, not implementation
}