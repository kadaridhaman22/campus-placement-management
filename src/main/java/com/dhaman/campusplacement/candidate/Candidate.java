package com.dhaman.campusplacement.candidate;
import jakarta.persistence.*;
@Entity @Table(name="candidates")
public class Candidate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String fullName;
 @Column(nullable=false,unique=true,length=180) private String email;
 @Column(length=30) private String phone;
 private Integer graduationYear;
 @Column(name="firebase_uid",unique=true,length=128) private String firebaseUid;
 protected Candidate(){}
 public Candidate(String fullName,String email,String phone,Integer graduationYear){this(fullName,email,phone,graduationYear,null);}
 public Candidate(String fullName,String email,String phone,Integer graduationYear,String firebaseUid){this.fullName=fullName;this.email=email;this.phone=phone;this.graduationYear=graduationYear;this.firebaseUid=firebaseUid;}
 public Long getId(){return id;} public String getFullName(){return fullName;} public String getEmail(){return email;}
 public String getPhone(){return phone;} public Integer getGraduationYear(){return graduationYear;} public String getFirebaseUid(){return firebaseUid;}
 public void update(String fullName,String email,String phone,Integer graduationYear){this.fullName=fullName;this.email=email;this.phone=phone;this.graduationYear=graduationYear;}
 public void linkFirebaseAccount(String uid,String phone){if(firebaseUid!=null&&!firebaseUid.equals(uid))throw new IllegalStateException("Candidate profile is already linked to another account");this.firebaseUid=uid;if(phone!=null&&!phone.isBlank())this.phone=phone;}
}
