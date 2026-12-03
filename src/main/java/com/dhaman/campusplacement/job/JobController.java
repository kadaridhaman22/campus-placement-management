package com.dhaman.campusplacement.job;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/jobs")
public class JobController {
 private final JobService service; public JobController(JobService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public JobResponse create(@Valid @RequestBody JobRequest request,@AuthenticationPrincipal Jwt jwt,Authentication auth){if(jwt==null)return service.create(request);return service.create(request,jwt.getSubject(),isOfficer(auth));}
 @GetMapping("/mine") public List<JobResponse> mine(@AuthenticationPrincipal Jwt jwt){if(jwt==null)return List.of();return service.findOwnedByFirebaseUser(jwt.getSubject());}
 @GetMapping public List<JobResponse> findAll(@RequestParam(defaultValue="true")boolean activeOnly){return service.findAll(activeOnly);}
 @GetMapping("/{id}") public JobResponse findById(@PathVariable Long id){return service.findById(id);}
 @PutMapping("/{id}") public JobResponse update(@PathVariable Long id,@Valid @RequestBody JobRequest request,@AuthenticationPrincipal Jwt jwt,Authentication auth){if(jwt==null)return service.update(id,request);return service.update(id,request,jwt.getSubject(),isOfficer(auth));}
 @PatchMapping("/{id}/close") public JobResponse close(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt,Authentication auth){if(jwt==null)return service.close(id);return service.close(id,jwt.getSubject(),isOfficer(auth));}
 private boolean isOfficer(Authentication auth){return auth!=null&&auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch("ROLE_PLACEMENT_OFFICER"::equals);}
}
