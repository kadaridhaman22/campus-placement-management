package com.dhaman.campusplacement.career;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CareerProfileRepository extends JpaRepository<CareerProfile, Long> {
    Optional<CareerProfile> findByCandidateId(Long candidateId);
}
