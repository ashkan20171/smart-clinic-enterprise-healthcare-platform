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
public class AnalyticsController {
    private final AnalyticsInsightsService analytics;
    public AnalyticsController(AnalyticsInsightsService analytics){this.analytics=analytics;}
    @GetMapping("/insights")
    public Map<String,Object> insights(@RequestParam(required=false) LocalDate asOf, Principal principal){
        return analytics.insights(principal.getName(),asOf);
    }
}
