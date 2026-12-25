package com.ashkan.smartclinic.notification;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.data.domain.Page;import org.springframework.http.HttpStatus;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/feedback")
public class FeedbackController {
 private final FeedbackService service;public FeedbackController(FeedbackService s){service=s;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public PatientFeedback submit(Authentication auth,@Valid @RequestBody FeedbackRequest r){return service.submit(auth.getName(),r.rating(),r.comment());}
 @GetMapping public Page<PatientFeedback> all(@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="20") @Min(1) @Max(100) int size){return service.all(page,size);}
 public record FeedbackRequest(@Min(1) @Max(5) int rating,@Size(max=2000) String comment){}
}
