package com.dhaman.campusplacement.security;
import com.dhaman.campusplacement.candidate.Candidate;
import com.dhaman.campusplacement.candidate.CandidateRepository;
import com.dhaman.campusplacement.common.DuplicateResourceException;
import com.dhaman.campusplacement.common.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;
@Service @Transactional
public class PortalAccountService {
 private final PortalUserRepository users; private final StudentRegistryRepository registry; private final CandidateRepository candidates;
 public PortalAccountService(PortalUserRepository users,StudentRegistryRepository registry,CandidateRepository candidates){this.users=users;this.registry=registry;this.candidates=candidates;}
 public PortalUserResponse registerStudent(StudentRegistrationRequest request,Jwt token){
  String uid=token.getSubject(); String email=token.getClaimAsString("email"); Boolean verified=token.getClaimAsBoolean("email_verified");
  if(uid==null||uid.isBlank()||email==null||email.isBlank()||!Boolean.TRUE.equals(verified)) throw new AccessDeniedException("Student registration requires a Firebase-authenticated account with a verified email address");
  StudentRegistryEntry entry=registry.findByStudentNumberIgnoreCase(request.studentNumber().trim()).orElseThrow(()->new ResourceNotFoundException("Approved student record",request.studentNumber()));
  String normalizedEmail=email.trim().toLowerCase(Locale.ROOT);
  if(!entry.isActive()||!entry.getUniversityEmail().equalsIgnoreCase(normalizedEmail)) throw new AccessDeniedException("The verified email does not match an active SR University student record");
  PortalUser existing=users.findByFirebaseUid(uid).orElse(null);
  if(existing!=null){if(existing.getRole()==PortalRole.STUDENT&&entry.isClaimedBy(uid))return PortalUserResponse.from(existing);throw new DuplicateResourceException("This Firebase account is already registered in the portal");}
  if(entry.getClaimedByFirebaseUid()!=null&&!entry.getClaimedByFirebaseUid().equals(uid))throw new DuplicateResourceException("This student record has already been claimed");
  PortalUser user=users.saveAndFlush(new PortalUser(uid,normalizedEmail,entry.getFullName(),PortalRole.STUDENT,null));
  String phone=token.getClaimAsString("phone_number");
  Candidate candidate=candidates.findByEmailIgnoreCase(normalizedEmail).orElse(null);
  if(candidate==null)candidates.save(new Candidate(entry.getFullName(),normalizedEmail,phone,entry.getGraduationYear(),uid));
  else if(candidate.getFirebaseUid()==null){candidate.linkFirebaseAccount(uid,phone);candidates.save(candidate);}
  else if(!uid.equals(candidate.getFirebaseUid()))throw new DuplicateResourceException("A candidate profile already exists for this email");
  entry.claim(uid); registry.save(entry); return PortalUserResponse.from(user);
 }
 @Transactional(readOnly=true) public AuthStatusResponse status(Jwt jwt){return users.findByFirebaseUidAndActiveTrue(jwt.getSubject()).map(u->new AuthStatusResponse(true,u.getDisplayName(),u.getEmail(),u.getRole().name(),u.getCompanyName())).orElseGet(()->new AuthStatusResponse(false,null,jwt.getClaimAsString("email"),null,null));}
 public StudentRegistryResponse addStudentToRegistry(StudentRegistryRequest request){
  String number=request.studentNumber().trim().toUpperCase(Locale.ROOT); String email=request.universityEmail().trim().toLowerCase(Locale.ROOT);
  if(registry.existsByStudentNumberIgnoreCase(number))throw new DuplicateResourceException("Student number already exists in the approved registry");
  if(registry.existsByUniversityEmailIgnoreCase(email))throw new DuplicateResourceException("University email already exists in the approved registry");
  return StudentRegistryResponse.from(registry.save(new StudentRegistryEntry(number,request.fullName(),email,request.graduationYear())));
 }
 @Transactional(readOnly=true) public List<StudentRegistryResponse> listStudentRegistry(){return registry.findAllByOrderByStudentNumberAsc().stream().map(StudentRegistryResponse::from).toList();}
 public PortalUserResponse provisionRecruiter(RecruiterProvisionRequest request){
  String uid=request.firebaseUid().trim(); if(users.findByFirebaseUid(uid).isPresent())throw new DuplicateResourceException("A portal account already exists for this Firebase UID");
  PortalUser user=users.save(new PortalUser(uid,request.email().trim().toLowerCase(Locale.ROOT),request.displayName().trim(),PortalRole.RECRUITER,request.companyName().trim())); return PortalUserResponse.from(user);
 }
 @Transactional(readOnly=true) public List<PortalUserResponse> listUsers(){return users.findAll().stream().map(PortalUserResponse::from).toList();}
}
