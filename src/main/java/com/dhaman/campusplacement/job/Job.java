package com.dhaman.campusplacement.job;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="jobs")
public class Job {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String title;
 @Column(nullable=false,length=120) private String company;
 @Column(nullable=false,length=120) private String location;
 @Column(nullable=false,length=4000) private String description;
 @Column(length=100) private String salaryRange;
 @Column(nullable=false) private boolean active=true;
 @Column(nullable=false) private LocalDateTime createdAt;
 @Column(name="created_by_firebase_uid",length=128) private String createdByFirebaseUid;
 protected Job(){}
 public Job(String title,String company,String location,String description,String salaryRange){this(title,company,location,description,salaryRange,null);}
 public Job(String title,String company,String location,String description,String salaryRange,String createdByFirebaseUid){this.title=title;this.company=company;this.location=location;this.description=description;this.salaryRange=salaryRange;this.createdByFirebaseUid=createdByFirebaseUid;this.active=true;}
 @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public String getTitle(){return title;} public String getCompany(){return company;} public String getLocation(){return location;}
 public String getDescription(){return description;} public String getSalaryRange(){return salaryRange;} public boolean isActive(){return active;}
 public LocalDateTime getCreatedAt(){return createdAt;} public String getCreatedByFirebaseUid(){return createdByFirebaseUid;}
 public void update(String title,String company,String location,String description,String salaryRange){this.title=title;this.company=company;this.location=location;this.description=description;this.salaryRange=salaryRange;}
 public void close(){this.active=false;}
}
