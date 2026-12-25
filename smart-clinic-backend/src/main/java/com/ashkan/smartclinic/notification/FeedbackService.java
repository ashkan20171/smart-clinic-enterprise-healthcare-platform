package com.ashkan.smartclinic.notification;
import com.ashkan.smartclinic.auth.*;import com.ashkan.smartclinic.common.ApiException;import com.ashkan.smartclinic.patient.*;import org.springframework.data.domain.*;import org.springframework.http.HttpStatus;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service public class FeedbackService {
 private final AppUserRepository users;private final PatientRepository patients;private final PatientFeedbackRepository feedback;
 public FeedbackService(AppUserRepository u,PatientRepository p,PatientFeedbackRepository f){users=u;patients=p;feedback=f;}
 @Transactional public PatientFeedback submit(String username,int rating,String comment){AppUser user=users.findByUsername(username).orElseThrow(()->ApiException.notFound("User"));if(user.getRole()!=UserRole.PATIENT||user.getPatientProfileId()==null)throw new ApiException(HttpStatus.FORBIDDEN,"A linked patient account is required");Patient patient=patients.findById(user.getPatientProfileId()).orElseThrow(()->ApiException.notFound("Patient"));return feedback.save(new PatientFeedback(patient,rating,comment));}
 @Transactional(readOnly=true) public Page<PatientFeedback> all(int page,int size){return feedback.findAllByOrderByCreatedAtDesc(PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt")));}
}
