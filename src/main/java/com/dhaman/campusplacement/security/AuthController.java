package com.dhaman.campusplacement.security;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
 private final PortalAccountService accounts; public AuthController(PortalAccountService accounts){this.accounts=accounts;}
 @GetMapping("/me") public AuthStatusResponse currentAccount(@AuthenticationPrincipal Jwt jwt){return accounts.status(jwt);}
 @PostMapping("/register/student") @ResponseStatus(HttpStatus.CREATED)
 public PortalUserResponse registerStudent(@Valid @RequestBody StudentRegistrationRequest request,@AuthenticationPrincipal Jwt jwt){return accounts.registerStudent(request,jwt);}
}
