package com.dhaman.campusplacement.security;
import com.dhaman.campusplacement.candidate.CandidateRepository;
import com.dhaman.campusplacement.common.DuplicateResourceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest @ActiveProfiles("test") @Transactional
class PortalAccountServiceTest {
 @Autowired private PortalAccountService accounts; @Autowired private StudentRegistryRepository registry;
 @Autowired private PortalUserRepository users; @Autowired private CandidateRepository candidates;
 @Test void verifiedUniversityEmailCanClaimOnlyItsApprovedStudentRecord(){
  String email="sru-"+System.nanoTime()+"@sru.edu.in";String number="SRU"+System.nanoTime();
  registry.save(new StudentRegistryEntry(number,"Test Student",email,2026));
  PortalUserResponse created=accounts.registerStudent(new StudentRegistrationRequest(number),token("firebase-student-1",email,true));
  assertEquals("STUDENT",created.role());assertTrue(registry.findByStudentNumberIgnoreCase(number).orElseThrow().isClaimedBy("firebase-student-1"));
  assertTrue(candidates.findByFirebaseUid("firebase-student-1").isPresent());assertEquals(PortalRole.STUDENT,users.findByFirebaseUid("firebase-student-1").orElseThrow().getRole());
 }
 @Test void unverifiedEmailCannotRegisterAsStudent(){
  String email="unverified-"+System.nanoTime()+"@sru.edu.in";String number="SRU"+System.nanoTime();registry.save(new StudentRegistryEntry(number,"Test Student",email,2026));
  assertThrows(AccessDeniedException.class,()->accounts.registerStudent(new StudentRegistrationRequest(number),token("firebase-unverified",email,false)));
 }
 @Test void verifiedEmailMustMatchApprovedStudentRecord(){
  String number="SRU"+System.nanoTime();registry.save(new StudentRegistryEntry(number,"Test Student","approved-"+System.nanoTime()+"@sru.edu.in",2026));
  assertThrows(AccessDeniedException.class,()->accounts.registerStudent(new StudentRegistrationRequest(number),token("firebase-wrong-email","someone@gmail.com",true)));
 }
 @Test void claimedStudentRecordCannotBeClaimedByAnotherFirebaseAccount(){
  String email="claimed-"+System.nanoTime()+"@sru.edu.in";String number="SRU"+System.nanoTime();registry.save(new StudentRegistryEntry(number,"Test Student",email,2026));
  accounts.registerStudent(new StudentRegistrationRequest(number),token("firebase-first",email,true));
  assertThrows(DuplicateResourceException.class,()->accounts.registerStudent(new StudentRegistrationRequest(number),token("firebase-second",email,true)));
 }
 private Jwt token(String uid,String email,boolean verified){return Jwt.withTokenValue("test-token").header("alg","none").claim("sub",uid).claim("email",email).claim("email_verified",verified).claim("phone_number","+919000000001").build();}
}
