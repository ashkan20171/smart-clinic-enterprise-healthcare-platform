package com.ashkan.smartclinic.doctor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.util.*;
@RestController @RequestMapping("/api/doctors")
public class DoctorController {
 private final DoctorService service;
 public DoctorController(DoctorService service){this.service=service;}
 @GetMapping public List<Doctor> all(@RequestParam(required=false) String specialty,@RequestParam(defaultValue="false") boolean activeOnly,Authentication a){return service.all(specialty,activeOnly,a.getName());}
 @GetMapping("/{id}") public Doctor get(@PathVariable Long id,Authentication a){return service.get(id,a.getName());}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Doctor create(@Valid @RequestBody DoctorRequest r,Authentication a){return service.create(r,a.getName());}
 @PutMapping("/{id}") public Doctor update(@PathVariable Long id,@Valid @RequestBody DoctorRequest r,Authentication a){return service.update(id,r,a.getName());}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id,Authentication a){service.delete(id,a.getName());}
}
