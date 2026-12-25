package com.ashkan.smartclinic.auth;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "app_users", uniqueConstraints = @UniqueConstraint(name = "uk_app_user_username", columnNames = "username"))
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80)
    private String username;
    @Column(nullable = false, length = 100)
    private String password;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24)
    private UserRole role;
    @Column(nullable = false)
    private boolean enabled = true;
    @Column(name = "doctor_profile_id")
    private Long doctorProfileId;
    @Column(name = "patient_profile_id")
    private Long patientProfileId;
    @Column(name = "branch_id")
    private Long branchId;
    @Column(name = "platform_admin", nullable = false)
    private boolean platformAdmin = false;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected AppUser() {}
    public AppUser(String username, String password, UserRole role) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.createdAt = Instant.now();
    }
    @PrePersist void onCreate() { if (createdAt == null) createdAt = Instant.now(); }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public UserRole getRole() { return role; }
    public boolean isEnabled() { return enabled; }
    public Instant getCreatedAt() { return createdAt; }
    public Long getDoctorProfileId() { return doctorProfileId; }
    public Long getPatientProfileId() { return patientProfileId; }
    public Long getBranchId() { return branchId; }
    public boolean isPlatformAdmin() { return platformAdmin; }
    public void setPlatformAdmin(boolean platformAdmin) { this.platformAdmin = platformAdmin; }
    public void assignBranch(Long branchId) { this.branchId = branchId; }
    public void assignDoctorProfile(Long id) { this.doctorProfileId = id; this.patientProfileId = null; }
    public void assignPatientProfile(Long id) { this.patientProfileId = id; this.doctorProfileId = null; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
