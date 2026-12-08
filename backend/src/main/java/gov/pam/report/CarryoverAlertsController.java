package gov.pam.report;

import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports/carryover-alerts")
public class CarryoverAlertsController {
    private final CarryoverAlertsService service;

    public CarryoverAlertsController(CarryoverAlertsService service) {
        this.service = service;
    }

    // Read-only; any authenticated user (see SecurityConfig).
    @GetMapping
    public CarryoverAlertsReport get() {
        return service.build(LocalDate.now());
    }
}
