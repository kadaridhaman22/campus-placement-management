package com.dhaman.campusplacement.candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CandidateRepository extends JpaRepository<Candidate,Long>{
 boolean existsByEmailIgnoreCase(String email);
 boolean existsByEmailIgnoreCaseAndIdNot(String email,Long id);
 Optional<Candidate> findByEmailIgnoreCase(String email);
 Optional<Candidate> findByFirebaseUid(String firebaseUid);
}
