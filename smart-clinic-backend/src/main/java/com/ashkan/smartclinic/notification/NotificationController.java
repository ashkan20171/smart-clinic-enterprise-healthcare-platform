package com.ashkan.smartclinic.notification;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.data.domain.Page;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/notifications")
public class NotificationController {
 private final NotificationService service;private final MessageTemplateRepository templates;
 public NotificationController(NotificationService s,MessageTemplateRepository t){service=s;templates=t;}
 @GetMapping public Page<NotificationMessage> list(@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="20") @Min(1) @Max(100) int size,java.security.Principal principal){return service.list(page,size,principal.getName());}
 @GetMapping("/templates") public java.util.List<MessageTemplate> templates(){return templates.findAll();}
 @PutMapping("/templates/{id}") public MessageTemplate update(@PathVariable Long id,@Valid @RequestBody TemplateUpdate r,java.security.Principal principal){return service.updateTemplate(id,r.subject(),r.body(),r.enabled(),principal.getName());}
 public record TemplateUpdate(@Size(max=160) String subject,@NotBlank @Size(max=3000) String body,boolean enabled){}
}
