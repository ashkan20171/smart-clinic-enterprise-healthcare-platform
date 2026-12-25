package com.ashkan.smartclinic.appointment;
import com.ashkan.smartclinic.common.ApiException;
import com.ashkan.smartclinic.patient.*;
import com.ashkan.smartclinic.doctor.*;
import com.ashkan.smartclinic.notification.NotificationService;
import com.ashkan.smartclinic.auth.TenantAccessService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
@Service
public class AppointmentService {
 private final AppointmentRepository repo; private final PatientService patients; private final DoctorService doctors; private final NotificationService notifications; private final TenantAccessService tenants;
 public AppointmentService(AppointmentRepository r,PatientService p,DoctorService d,NotificationService n,TenantAccessService t){repo=r;patients=p;doctors=d;notifications=n;tenants=t;}
 public List<Appointment> all(LocalDate date,String username){Long branch=tenants.branchId(username);if(branch==null)return date==null?repo.findAll():repo.findByStartAtBetween(date.atStartOfDay(),date.plusDays(1).atStartOfDay().minusNanos(1));return date==null?repo.findByPatient_BranchId(branch):repo.findByPatient_BranchIdAndStartAtBetween(branch,date.atStartOfDay(),date.plusDays(1).atStartOfDay().minusNanos(1));}
 public Appointment get(Long id,String username){Appointment a=repo.findById(id).orElseThrow(()->ApiException.notFound("Appointment"));tenants.requireBranch(username,a.getPatient().getBranchId());return a;}
 private void validate(AppointmentRequest r,Long exclude,String username){
  if(!r.endAt().isAfter(r.startAt()))throw new ApiException(org.springframework.http.HttpStatus.BAD_REQUEST,"Appointment end time must be after start time");
  if(r.startAt().isBefore(LocalDateTime.now()))throw new ApiException(org.springframework.http.HttpStatus.BAD_REQUEST,"Appointment cannot be scheduled in the past");
  Doctor d=doctors.get(r.doctorId(),username); Patient p=patients.get(r.patientId(),username); if(!Objects.equals(d.getBranchId(),p.getBranchId()))throw ApiException.conflict("Patient and doctor must belong to the same branch"); if(!d.isActive())throw ApiException.conflict("Cannot book an inactive doctor");
  if(repo.hasDoctorConflict(r.doctorId(),r.startAt(),r.endAt(),exclude))throw ApiException.conflict("Doctor already has an appointment during this time");
 }
 @Transactional public Appointment create(AppointmentRequest r,String username){validate(r,null,username);Appointment saved=repo.save(new Appointment(patients.get(r.patientId(),username),doctors.get(r.doctorId(),username),r.startAt(),r.endAt(),r.notes()));notifications.appointmentCreated(saved);return saved;}
 @Transactional public Appointment update(Long id,AppointmentRequest r,String username){Appointment a=get(id,username);if(a.getStatus()==AppointmentStatus.CANCELLED||a.getStatus()==AppointmentStatus.COMPLETED)throw ApiException.conflict("A cancelled or completed appointment cannot be edited");validate(r,id,username);if(!a.getPatient().getId().equals(r.patientId())||!a.getDoctor().getId().equals(r.doctorId()))throw ApiException.conflict("Changing patient or doctor is not supported; create a new appointment");a.update(r.startAt(),r.endAt(),r.notes());return repo.save(a);}
 @Transactional public Appointment changeStatus(Long id,AppointmentStatus status,String username){Appointment a=get(id,username);if(a.getStatus()==AppointmentStatus.COMPLETED||a.getStatus()==AppointmentStatus.CANCELLED)throw ApiException.conflict("This appointment is already closed");a.setStatus(status);Appointment saved=repo.save(a);notifications.appointmentStatusChanged(saved);return saved;}
 public void delete(Long id,String username){repo.delete(get(id,username));}
 public long todayCount(){LocalDate t=LocalDate.now();return repo.countByStartAtBetween(t.atStartOfDay(),t.plusDays(1).atStartOfDay());}
 public long todayCount(String username){LocalDate t=LocalDate.now();Long branch=tenants.branchId(username);return branch==null?todayCount():repo.countByPatient_BranchIdAndStartAtBetween(branch,t.atStartOfDay(),t.plusDays(1).atStartOfDay());}
 public long count(String username){Long branch=tenants.branchId(username);return branch==null?repo.count():repo.countByPatient_BranchId(branch);}
 public long countByStatus(AppointmentStatus status,String username){Long branch=tenants.branchId(username);return branch==null?repo.countByStatus(status):repo.countByPatient_BranchIdAndStatus(branch,status);}
 public long count(){return repo.count();}
 public long countByStatus(AppointmentStatus s){return repo.countByStatus(s);}
}
