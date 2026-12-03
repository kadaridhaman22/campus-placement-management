package com.dhaman.campusplacement.application;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/applications")
public class JobApplicationController {
 private final JobApplicationService service;public JobApplicationController(JobApplicationService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public JobApplicationResponse apply(@Valid @RequestBody ApplyRequest request){return service.apply(request);}
 @PostMapping("/me") @ResponseStatus(HttpStatus.CREATED) public JobApplicationResponse applyForStudent(@Valid @RequestBody ApplyForJobRequest request,@AuthenticationPrincipal Jwt jwt){return service.applyForFirebaseUser(jwt.getSubject(),request);}
 @GetMapping("/me") public List<JobApplicationResponse> myApplications(@AuthenticationPrincipal Jwt jwt){return service.findForFirebaseUser(jwt.getSubject());}
 @GetMapping("/candidate/{candidateId}") public List<JobApplicationResponse> findForCandidate(@PathVariable Long candidateId){return service.findForCandidate(candidateId);}
 @GetMapping("/job/{jobId}") public List<JobApplicationResponse> findForJob(@PathVariable Long jobId,@AuthenticationPrincipal Jwt jwt,Authentication auth){if(jwt==null)return service.findForJob(jobId);return service.findForJob(jobId,jwt.getSubject(),isOfficer(auth));}
 @PatchMapping("/{applicationId}/status") public JobApplicationResponse updateStatus(@PathVariable Long applicationId,@Valid @RequestBody StatusUpdateRequest request,@AuthenticationPrincipal Jwt jwt,Authentication auth){if(jwt==null)return service.updateStatus(applicationId,request.status());return service.updateStatus(applicationId,request.status(),jwt.getSubject(),isOfficer(auth));}
 private boolean isOfficer(Authentication auth){return auth!=null&&auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch("ROLE_PLACEMENT_OFFICER"::equals);}
}
