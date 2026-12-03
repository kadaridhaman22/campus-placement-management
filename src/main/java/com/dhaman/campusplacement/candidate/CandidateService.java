package com.dhaman.campusplacement.candidate;
import com.dhaman.campusplacement.common.DuplicateResourceException;
import com.dhaman.campusplacement.common.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @Transactional
public class CandidateService {
 private final CandidateRepository candidates; public CandidateService(CandidateRepository candidates){this.candidates=candidates;}
 public CandidateResponse create(CandidateRequest request){if(candidates.existsByEmailIgnoreCase(request.email()))throw new DuplicateResourceException("A candidate with this email already exists");return CandidateResponse.from(candidates.save(new Candidate(request.fullName(),request.email(),request.phone(),request.graduationYear())));}
 @Transactional(readOnly=true) public List<CandidateResponse> findAll(){return candidates.findAll().stream().map(CandidateResponse::from).toList();}
 @Transactional(readOnly=true) public CandidateResponse findById(Long id){return CandidateResponse.from(getCandidate(id));}
 public CandidateResponse update(Long id,CandidateRequest request){Candidate c=getCandidate(id);if(candidates.existsByEmailIgnoreCaseAndIdNot(request.email(),id))throw new DuplicateResourceException("A candidate with this email already exists");c.update(request.fullName(),request.email(),request.phone(),request.graduationYear());return CandidateResponse.from(candidates.save(c));}
 @Transactional(readOnly=true) public CandidateResponse findForFirebaseUser(String uid){return candidates.findByFirebaseUid(uid).map(CandidateResponse::from).orElseThrow(()->new ResourceNotFoundException("Student profile",uid));}
 public CandidateResponse updateForFirebaseUser(String uid,CandidateRequest request){Candidate c=candidates.findByFirebaseUid(uid).orElseThrow(()->new ResourceNotFoundException("Student profile",uid));if(candidates.existsByEmailIgnoreCaseAndIdNot(request.email(),c.getId()))throw new DuplicateResourceException("A candidate with this email already exists");if(!c.getEmail().equalsIgnoreCase(request.email()))throw new AccessDeniedException("A student cannot change the verified login email through profile editing");c.update(request.fullName(),request.email(),request.phone(),request.graduationYear());return CandidateResponse.from(candidates.save(c));}
 private Candidate getCandidate(Long id){return candidates.findById(id).orElseThrow(()->new ResourceNotFoundException("Candidate",id));}
}
