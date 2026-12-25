package com.ashkan.smartclinic.appointment;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.time.LocalDate;
import java.util.*;
@RestController @RequestMapping("/api/appointments")
public class AppointmentController {
 private final AppointmentService service;
 public AppointmentController(AppointmentService s){service=s;}
 @GetMapping public List<Appointment> all(@RequestParam(required=false) LocalDate date,Authentication a){return service.all(date,a.getName());}
 @GetMapping("/{id}") public Appointment get(@PathVariable Long id,Authentication a){return service.get(id,a.getName());}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Appointment create(@Valid @RequestBody AppointmentRequest r,Authentication a){return service.create(r,a.getName());}
 @PutMapping("/{id}") public Appointment update(@PathVariable Long id,@Valid @RequestBody AppointmentRequest r,Authentication a){return service.update(id,r,a.getName());}
 @PatchMapping("/{id}/status") public Appointment status(@PathVariable Long id,@Valid @RequestBody StatusRequest r,Authentication a){return service.changeStatus(id,r.status(),a.getName());}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id,Authentication a){service.delete(id,a.getName());}
}
