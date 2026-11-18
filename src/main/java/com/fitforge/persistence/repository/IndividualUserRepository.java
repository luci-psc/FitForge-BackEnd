package com.fitforge.persistence.repository;

import com.fitforge.persistence.IndividualUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IndividualUserRepository extends JpaRepository<IndividualUserEntity, Long> {

    List<IndividualUserEntity> findByCoachId(Long coachId);

    Optional<IndividualUserEntity> findByPersonEmail(String email);
}