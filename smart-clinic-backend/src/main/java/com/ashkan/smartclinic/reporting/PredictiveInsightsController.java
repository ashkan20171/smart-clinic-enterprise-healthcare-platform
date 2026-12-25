package com.ashkan.smartclinic.reporting;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class PredictiveInsightsController {
    private final PredictiveInsightsService predictions;
    public PredictiveInsightsController(PredictiveInsightsService predictions) { this.predictions = predictions; }

    @GetMapping("/predictions")
    public Map<String, Object> predictions(@RequestParam(required = false) LocalDate asOf, Principal principal) {
        return predictions.predictions(principal.getName(), asOf);
    }
}
