package com.dhaman.campusplacement.security;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/admin")
public class PlacementAdminController {
 private final PortalAccountService accounts; public PlacementAdminController(PortalAccountService accounts){this.accounts=accounts;}
 @PostMapping("/student-registry") @ResponseStatus(HttpStatus.CREATED) public StudentRegistryResponse addStudent(@Valid @RequestBody StudentRegistryRequest request){return accounts.addStudentToRegistry(request);}
 @GetMapping("/student-registry") public List<StudentRegistryResponse> listStudents(){return accounts.listStudentRegistry();}
 @PostMapping("/recruiters") @ResponseStatus(HttpStatus.CREATED) public PortalUserResponse provisionRecruiter(@Valid @RequestBody RecruiterProvisionRequest request){return accounts.provisionRecruiter(request);}
 @GetMapping("/users") public List<PortalUserResponse> listUsers(){return accounts.listUsers();}
}
