package com.fitforge.persistence.repository;

import com.fitforge.persistence.CoachEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CoachRepository extends JpaRepository<CoachEntity, Long> {
    Optional<CoachEntity> findByPersonEmail(String email);
}