package com.dhaman.campusplacement.security;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface StudentRegistryRepository extends JpaRepository<StudentRegistryEntry,Long>{
 Optional<StudentRegistryEntry> findByStudentNumberIgnoreCase(String studentNumber);
 boolean existsByStudentNumberIgnoreCase(String studentNumber);
 boolean existsByUniversityEmailIgnoreCase(String universityEmail);
 List<StudentRegistryEntry> findAllByOrderByStudentNumberAsc();
}
