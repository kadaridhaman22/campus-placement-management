package com.dhaman.campusplacement.security;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
@Configuration @EnableMethodSecurity
public class SecurityConfiguration {
 private static final String JWKS="https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com";
 @Bean @ConditionalOnProperty(name="app.security.mode",havingValue="development",matchIfMissing=true)
 SecurityFilterChain developmentSecurityFilterChain(HttpSecurity http)throws Exception{
  http.csrf(AbstractHttpConfigurer::disable).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a.anyRequest().permitAll());return http.build();
 }
 @Bean @ConditionalOnProperty(name="app.security.mode",havingValue="firebase")
 SecurityFilterChain firebaseSecurityFilterChain(HttpSecurity http,JwtAuthenticationConverter converter)throws Exception{
  http.csrf(AbstractHttpConfigurer::disable).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a
   .requestMatchers("/api/v1/health").permitAll()
   .requestMatchers(HttpMethod.GET,"/api/v1/jobs/mine").hasAnyAuthority("ROLE_RECRUITER","ROLE_PLACEMENT_OFFICER")
   .requestMatchers(HttpMethod.GET,"/api/v1/jobs","/api/v1/jobs/**").permitAll()
   .requestMatchers("/api/v1/auth/**").authenticated()
   .requestMatchers("/api/v1/admin/**").hasAuthority("ROLE_PLACEMENT_OFFICER")
   .requestMatchers("/api/v1/candidates/me").hasAuthority("ROLE_STUDENT")
   .requestMatchers("/api/v1/candidates/**").hasAuthority("ROLE_PLACEMENT_OFFICER")
   .requestMatchers("/api/v1/applications/me").hasAuthority("ROLE_STUDENT")
   .requestMatchers(HttpMethod.GET,"/api/v1/applications/job/**").hasAnyAuthority("ROLE_RECRUITER","ROLE_PLACEMENT_OFFICER")
   .requestMatchers(HttpMethod.PATCH,"/api/v1/applications/**").hasAnyAuthority("ROLE_RECRUITER","ROLE_PLACEMENT_OFFICER")
   .requestMatchers("/api/v1/applications/**").hasAuthority("ROLE_PLACEMENT_OFFICER")
   .requestMatchers(HttpMethod.POST,"/api/v1/jobs/**").hasAnyAuthority("ROLE_RECRUITER","ROLE_PLACEMENT_OFFICER")
   .requestMatchers(HttpMethod.PUT,"/api/v1/jobs/**").hasAnyAuthority("ROLE_RECRUITER","ROLE_PLACEMENT_OFFICER")
   .requestMatchers(HttpMethod.PATCH,"/api/v1/jobs/**").hasAnyAuthority("ROLE_RECRUITER","ROLE_PLACEMENT_OFFICER")
   .anyRequest().authenticated()).oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(converter)));return http.build();
 }
 @Bean @ConditionalOnProperty(name="app.security.mode",havingValue="firebase")
 JwtDecoder firebaseJwtDecoder(@Value("§{app.security.firebase.project-id}")String projectId){
  NimbusJwtDecoder decoder=NimbusJwtDecoder.withJwkSetUri(JWKS).jwsAlgorithm(SignatureAlgorithm.RS256).build();
  OAuth2TokenValidator<Jwt> issuer=JwtValidators.createDefaultWithIssuer("https://securetoken.google.com/"+projectId);
  OAuth2TokenValidator<Jwt> claims=token->{
   if(!token.getAudience().contains(projectId))return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Firebase token audience does not match this project",null));
   if(token.getSubject()==null||token.getSubject().isBlank())return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Firebase token subject is missing",null));
   Instant authTime=token.getClaimAsInstant("auth_time");if(authTime==null||authTime.isAfter(Instant.now().plusSeconds(30)))return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Firebase authentication time is invalid",null));
   return OAuth2TokenValidatorResult.success();};
  decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuer,claims));return decoder;
 }
 @Bean @ConditionalOnProperty(name="app.security.mode",havingValue="firebase")
 JwtAuthenticationConverter firebaseJwtAuthenticationConverter(PortalUserRepository users,@Value("§{app.security.bootstrap-placement-officer-uids:}")String configured){
  Set<String> officerUids=Arrays.stream(configured.split(",")).map(String::trim).filter(v->!v.isEmpty()).collect(Collectors.toUnmodifiableSet());
  Converter<Jwt,Collection<GrantedAuthority>> authorities=jwt->{String uid=jwt.getSubject();if(officerUids.contains(uid))return List.of(new SimpleGrantedAuthority("ROLE_PLACEMENT_OFFICER"));return users.findByFirebaseUidAndActiveTrue(uid).<Collection<GrantedAuthority>>map(u->List.of(new SimpleGrantedAuthority("ROLE_"+u.getRole().name()))).orElseGet(List::of);};
  JwtAuthenticationConverter converter=new JwtAuthenticationConverter();converter.setJwtGrantedAuthoritiesConverter(authorities);return converter;
 }
}
