package com.dhaman.campusplacement.security;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="student_registry")
public class StudentRegistryEntry {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="student_number",nullable=false,unique=true,length=40) private String studentNumber;
 @Column(name="full_name",nullable=false,length=120) private String fullName;
 @Column(name="university_email",nullable=false,unique=true,length=180) private String universityEmail;
 @Column(name="graduation_year",nullable=false) private Integer graduationYear;
 @Column(nullable=false) private boolean active=true;
 @Column(name="claimed_by_firebase_uid",unique=true,length=128) private String claimedByFirebaseUid;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 protected StudentRegistryEntry(){}
 public StudentRegistryEntry(String studentNumber,String fullName,String universityEmail,Integer graduationYear){this.studentNumber=studentNumber.trim().toUpperCase();this.fullName=fullName.trim();this.universityEmail=universityEmail.trim().toLowerCase();this.graduationYear=graduationYear;}
 @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public String getStudentNumber(){return studentNumber;} public String getFullName(){return fullName;}
 public String getUniversityEmail(){return universityEmail;} public Integer getGraduationYear(){return graduationYear;} public boolean isActive(){return active;}
 public String getClaimedByFirebaseUid(){return claimedByFirebaseUid;} public void claim(String uid){this.claimedByFirebaseUid=uid;}
 public boolean isClaimedBy(String uid){return uid!=null&&uid.equals(claimedByFirebaseUid);}
}
