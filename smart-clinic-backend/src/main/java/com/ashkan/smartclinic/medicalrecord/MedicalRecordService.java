package com.ashkan.smartclinic.medicalrecord;

import com.ashkan.smartclinic.auth.*;
import com.ashkan.smartclinic.common.ApiException;
import com.ashkan.smartclinic.patient.PatientService;
import com.ashkan.smartclinic.doctor.DoctorService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class MedicalRecordService {
 private final MedicalRecordRepository repo; private final PatientService patients; private final DoctorService doctors; private final AppUserRepository users; private final TenantAccessService tenants;
 public MedicalRecordService(MedicalRecordRepository r,PatientService p,DoctorService d,AppUserRepository u,TenantAccessService t){repo=r;patients=p;doctors=d;users=u;tenants=t;}
 private AppUser user(String username){return users.findByUsername(username).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Authenticated user not found"));}
 public List<MedicalRecord> all(Long patientId,String username){
  AppUser u=user(username); Long branch=tenants.branchId(username);
  return switch(u.getRole()){
   case ADMIN -> branch==null?(patientId==null?repo.findAll():repo.findByPatientIdOrderByCreatedAtDesc(patientId)):(patientId==null?repo.findByPatient_BranchIdOrderByCreatedAtDesc(branch):repo.findByPatientIdAndPatient_BranchIdOrderByCreatedAtDesc(patientId,branch));
   case DOCTOR -> {if(u.getDoctorProfileId()==null)throw new ApiException(HttpStatus.FORBIDDEN,"Doctor account is not linked to a doctor profile"); yield patientId==null?repo.findByDoctorIdOrderByCreatedAtDesc(u.getDoctorProfileId()):repo.findByPatientIdAndDoctorIdOrderByCreatedAtDesc(patientId,u.getDoctorProfileId());}
   case PATIENT -> {if(u.getPatientProfileId()==null)throw new ApiException(HttpStatus.FORBIDDEN,"Patient account is not linked to a patient profile"); yield repo.findByPatientIdOrderByCreatedAtDesc(u.getPatientProfileId());}
   default -> throw new ApiException(HttpStatus.FORBIDDEN,"You are not allowed to access medical records");
  };
 }
 public MedicalRecord get(Long id,String username){AppUser u=user(username); return switch(u.getRole()){case ADMIN -> {Long branch=tenants.branchId(username); yield (branch==null?repo.findById(id):repo.findByIdAndPatient_BranchId(id,branch)).orElseThrow(()->ApiException.notFound("Medical record"));}case DOCTOR -> repo.findByIdAndDoctorId(id,requiredDoctor(u)).orElseThrow(()->ApiException.notFound("Medical record"));case PATIENT -> repo.findByIdAndPatientId(id,requiredPatient(u)).orElseThrow(()->ApiException.notFound("Medical record"));default -> throw new ApiException(HttpStatus.FORBIDDEN,"You are not allowed to access medical records");};}
 private Long requiredDoctor(AppUser u){if(u.getDoctorProfileId()==null)throw new ApiException(HttpStatus.FORBIDDEN,"Doctor account is not linked to a doctor profile");return u.getDoctorProfileId();}
 private Long requiredPatient(AppUser u){if(u.getPatientProfileId()==null)throw new ApiException(HttpStatus.FORBIDDEN,"Patient account is not linked to a patient profile");return u.getPatientProfileId();}
 @Transactional public MedicalRecord create(MedicalRecordRequest r,String username){AppUser u=user(username); if(u.getRole()!=UserRole.ADMIN && u.getRole()!=UserRole.DOCTOR)throw new ApiException(HttpStatus.FORBIDDEN,"Only doctors and administrators can create medical records"); if(u.getRole()==UserRole.DOCTOR && !Objects.equals(requiredDoctor(u),r.doctorId()))throw new ApiException(HttpStatus.FORBIDDEN,"Doctors can only create records under their own profile"); return repo.save(new MedicalRecord(patients.get(r.patientId(),username),doctors.get(r.doctorId(),username),r.diagnosis(),r.treatment(),r.prescription(),r.notes()));}
 @Transactional public MedicalRecord update(Long id,MedicalRecordRequest r,String username){AppUser u=user(username);MedicalRecord m=get(id,username);if(u.getRole()!=UserRole.ADMIN && !Objects.equals(m.getDoctor().getId(),r.doctorId()))throw new ApiException(HttpStatus.FORBIDDEN,"Doctors can only update their own records");if(!m.getPatient().getId().equals(r.patientId())||!m.getDoctor().getId().equals(r.doctorId()))throw ApiException.conflict("Changing patient or doctor on an existing medical record is not supported");m.update(r.diagnosis(),r.treatment(),r.prescription(),r.notes());return repo.save(m);}
 @Transactional public void delete(Long id,String username){AppUser u=user(username);if(u.getRole()!=UserRole.ADMIN)throw new ApiException(HttpStatus.FORBIDDEN,"Only administrators can delete medical records");repo.delete(get(id,username));}
 public long count(){return repo.count();}
 public long count(String username){Long branch=tenants.branchId(username);return branch==null?repo.count():repo.countByPatient_BranchId(branch);}
}
