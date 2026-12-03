package com.dhaman.campusplacement.security;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="portal_users")
public class PortalUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="firebase_uid",nullable=false,unique=true,length=128) private String firebaseUid;
 @Column(length=180) private String email;
 @Column(name="display_name",nullable=false,length=120) private String displayName;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private PortalRole role;
 @Column(name="company_name",length=160) private String companyName;
 @Column(nullable=false) private boolean active=true;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 protected PortalUser() {}
 public PortalUser(String firebaseUid,String email,String displayName,PortalRole role,String companyName){this.firebaseUid=firebaseUid;this.email=email;this.displayName=displayName;this.role=role;this.companyName=companyName;}
 @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public String getFirebaseUid(){return firebaseUid;} public String getEmail(){return email;}
 public String getDisplayName(){return displayName;} public PortalRole getRole(){return role;} public String getCompanyName(){return companyName;}
 public boolean isActive(){return active;} public void deactivate(){this.active=false;}
}
