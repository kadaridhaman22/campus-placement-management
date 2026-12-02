package com.dhaman.campusplacement.candidate;

import jakarta.persistence.*;

@Entity
@Table(name = "candidates")
public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Column(length = 30)
    private String phone;

    private Integer graduationYear;

    protected Candidate() {}

    public Candidate(String fullName, String email, String phone, Integer graduationYear) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.graduationYear = graduationYear;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Integer getGraduationYear() { return graduationYear; }

    public void update(String fullName, String email, String phone, Integer graduationYear) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.graduationYear = graduationYear;
    }
}
