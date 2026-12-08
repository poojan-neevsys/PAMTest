package gov.pam.report;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class CloseoutAlertsController {

    // AB ST-003, criterion 2: filter pre-set to the closeout alerts BR-ALR-21 to 23.
    static final List<String> CLOSEOUT_ALERTS = List.of("BR-ALR-21", "BR-ALR-22", "BR-ALR-23");

    private final CloseoutAlertSource source;

    public CloseoutAlertsController(CloseoutAlertSource source) {
        this.source = source;
    }

    // Read-only report.
    @GetMapping("/closeout-alerts")
    public CloseoutAlertsReport closeoutAlerts() {
        return new CloseoutAlertsReport(
                List.of(
                        tile("readyCloseouts", "Grants with Ready Closeouts"),
                        tile("closeoutPeriods", "Closeout Periods"),
                        tile("pastDueCloseouts", "Past Due Closeouts")),
                CLOSEOUT_ALERTS,
                source.findRows(CLOSEOUT_ALERTS));
    }

    private Tile tile(String key, String label) {
        int[] m = source.metric(key);
        if (m == null || m.length < 2) {
            throw EmptyCloseoutAlertSource.unavailable();
        }
        return new Tile(key, label, m[0], m[0] - m[1]);
    }
}
