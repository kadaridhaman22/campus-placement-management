package com.dhaman.campusplacement.application;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    boolean existsByCandidate_IdAndJob_Id(Long candidateId, Long jobId);
    List<JobApplication> findByCandidate_IdOrderByAppliedAtDesc(Long candidateId);
    List<JobApplication> findByJob_IdOrderByAppliedAtDesc(Long jobId);
}
