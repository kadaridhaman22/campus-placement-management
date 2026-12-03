package com.dhaman.campusplacement.security;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface PortalUserRepository extends JpaRepository<PortalUser,Long>{
 Optional<PortalUser> findByFirebaseUid(String firebaseUid);
 Optional<PortalUser> findByFirebaseUidAndActiveTrue(String firebaseUid);
}
