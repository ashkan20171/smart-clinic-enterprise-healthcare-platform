package com.ashkan.smartclinic.dashboard;
import com.ashkan.smartclinic.auth.TenantAccessService;
import com.ashkan.smartclinic.patient.PatientService;
import com.ashkan.smartclinic.doctor.DoctorService;
import com.ashkan.smartclinic.appointment.*;
import com.ashkan.smartclinic.medicalrecord.MedicalRecordService;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.*;
@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
 private final PatientService patients; private final DoctorService doctors; private final AppointmentService appointments; private final MedicalRecordService records; private final TenantAccessService tenants;
 public DashboardController(PatientService p,DoctorService d,AppointmentService a,MedicalRecordService r,TenantAccessService t){patients=p;doctors=d;appointments=a;records=r;tenants=t;}
 @GetMapping public Map<String,Object> summary(Principal principal){
  String username=principal.getName(); Long branchId=tenants.branchId(username);
  Map<String,Object> m=new LinkedHashMap<>();m.put("branchId",branchId);m.put("scope",branchId==null?"PLATFORM":"BRANCH");
  m.put("patients",patients.count(username));m.put("doctors",doctors.count(username));m.put("appointments",appointments.count(username));m.put("todayAppointments",appointments.todayCount(username));
  m.put("scheduledAppointments",appointments.countByStatus(AppointmentStatus.SCHEDULED,username));m.put("confirmedAppointments",appointments.countByStatus(AppointmentStatus.CONFIRMED,username));m.put("completedAppointments",appointments.countByStatus(AppointmentStatus.COMPLETED,username));m.put("cancelledAppointments",appointments.countByStatus(AppointmentStatus.CANCELLED,username));m.put("medicalRecords",records.count(username));return m;
 }
}
