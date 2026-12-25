package com.ashkan.smartclinic.medicalrecord;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/medical-records")
public class MedicalRecordController {
 private final MedicalRecordService service;
 public MedicalRecordController(MedicalRecordService s){service=s;}
 @GetMapping public List<MedicalRecord> all(@RequestParam(required=false) Long patientId,Authentication auth){return service.all(patientId,auth.getName());}
 @GetMapping("/{id}") public MedicalRecord get(@PathVariable Long id,Authentication auth){return service.get(id,auth.getName());}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public MedicalRecord create(@Valid @RequestBody MedicalRecordRequest r,Authentication auth){return service.create(r,auth.getName());}
 @PutMapping("/{id}") public MedicalRecord update(@PathVariable Long id,@Valid @RequestBody MedicalRecordRequest r,Authentication auth){return service.update(id,r,auth.getName());}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id,Authentication auth){service.delete(id,auth.getName());}
}
