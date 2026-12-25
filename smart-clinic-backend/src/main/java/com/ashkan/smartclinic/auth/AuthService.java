package com.ashkan.smartclinic.auth;

import com.ashkan.smartclinic.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AuthService {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final com.ashkan.smartclinic.doctor.DoctorRepository doctors;
    private final com.ashkan.smartclinic.patient.PatientRepository patients;
    private final com.ashkan.smartclinic.enterprise.BranchRepository branches;
    public AuthService(AppUserRepository users, PasswordEncoder encoder, AuthenticationManager authenticationManager, JwtService jwtService, com.ashkan.smartclinic.doctor.DoctorRepository doctors, com.ashkan.smartclinic.patient.PatientRepository patients, com.ashkan.smartclinic.enterprise.BranchRepository branches) {
        this.users = users; this.encoder = encoder; this.authenticationManager = authenticationManager; this.jwtService = jwtService; this.doctors = doctors; this.patients = patients; this.branches = branches;
    }
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        AppUser user = users.findByUsername(request.username()).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));
        return new AuthResponse(jwtService.generateToken(user), "Bearer", jwtService.expirationTime(), user.getUsername(), user.getRole(), user.getBranchId(), user.isPlatformAdmin());
    }
    @Transactional(readOnly = true) public AppUser currentUser(String username) { return users.findByUsername(username).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found")); }
    @Transactional public UserSummary createUser(RegisterUserRequest request) {
        if (users.existsByUsername(request.username())) throw new ApiException(HttpStatus.CONFLICT, "Username is already registered");
        AppUser user = users.save(new AppUser(request.username(), encoder.encode(request.password()), request.role()));
        return UserSummary.from(user);
    }
    @Transactional(readOnly = true) public List<UserSummary> users() {
        return users.findAll().stream().map(UserSummary::from).toList();
    }
    @Transactional public UserSummary assignProfile(Long id, ProfileAssignmentRequest request) {
        AppUser user = users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        String type = request.profileType().trim().toUpperCase(java.util.Locale.ROOT);
        if (type.equals("DOCTOR") && user.getRole() == UserRole.DOCTOR) {
            var doctor = doctors.findById(request.profileId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Doctor profile not found"));
            if (user.getBranchId() != null && !user.getBranchId().equals(doctor.getBranchId())) throw new ApiException(HttpStatus.CONFLICT, "Doctor profile belongs to another branch");
            user.assignDoctorProfile(request.profileId());
        } else if (type.equals("PATIENT") && user.getRole() == UserRole.PATIENT) {
            var patient = patients.findById(request.profileId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Patient profile not found"));
            if (user.getBranchId() != null && !user.getBranchId().equals(patient.getBranchId())) throw new ApiException(HttpStatus.CONFLICT, "Patient profile belongs to another branch");
            user.assignPatientProfile(request.profileId());
        } else { throw new ApiException(HttpStatus.BAD_REQUEST, "Profile type must match the user's DOCTOR or PATIENT role"); }
        return UserSummary.from(user);
    }

    @Transactional public UserSummary assignBranch(Long id, Long branchId) {
        AppUser user = users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.isPlatformAdmin() && branchId != null) throw new ApiException(HttpStatus.CONFLICT, "The platform administrator cannot be restricted to a branch");
        if (branchId != null && !branches.existsById(branchId)) throw new ApiException(HttpStatus.NOT_FOUND, "Branch not found");
        if (user.getDoctorProfileId() != null && branchId != null) {
            var doctor = doctors.findById(user.getDoctorProfileId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Doctor profile not found"));
            if (!branchId.equals(doctor.getBranchId())) throw new ApiException(HttpStatus.CONFLICT, "Assigned doctor profile belongs to another branch");
        }
        if (user.getPatientProfileId() != null && branchId != null) {
            var patient = patients.findById(user.getPatientProfileId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Patient profile not found"));
            if (!branchId.equals(patient.getBranchId())) throw new ApiException(HttpStatus.CONFLICT, "Assigned patient profile belongs to another branch");
        }
        user.assignBranch(branchId);
        return UserSummary.from(user);
    }
    @Transactional public UserSummary setEnabled(Long id, boolean enabled) {
        AppUser user = users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        user.setEnabled(enabled);
        return UserSummary.from(user);
    }
}
