package com.ashkan.smartclinic.reporting;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
public class ManagementAssistantController {
    private final ManagementAssistantService assistant;
    public ManagementAssistantController(ManagementAssistantService assistant) { this.assistant = assistant; }

    @PostMapping("/ask")
    public Map<String, Object> ask(@Valid @RequestBody ManagementAssistantRequest request, Principal principal) {
        return assistant.ask(principal.getName(), request.question());
    }
}
