package com.ashkan.smartclinic.patient;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.util.*;
@RestController @RequestMapping("/api/patients")
public class PatientController {
 private final PatientService service;
 public PatientController(PatientService service){this.service=service;}
 @GetMapping public List<Patient> all(@RequestParam(required=false) String q,Authentication a){return service.all(q,a.getName());}
 @GetMapping("/{id}") public Patient get(@PathVariable Long id,Authentication a){return service.get(id,a.getName());}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Patient create(@Valid @RequestBody PatientRequest r,Authentication a){return service.create(r,a.getName());}
 @PutMapping("/{id}") public Patient update(@PathVariable Long id,@Valid @RequestBody PatientRequest r,Authentication a){return service.update(id,r,a.getName());}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id,Authentication a){service.delete(id,a.getName());}
}
