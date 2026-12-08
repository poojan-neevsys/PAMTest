package gov.pam.report;

/** One grid row of the Closeout Alerts report (FR-RPT-03). */
public record CloseoutAlertRow(
        String fain,
        java.util.List<String> alerts,
        String recipient,
        String budgetPeriod,
        String projectPeriod,
        Integer daysUntilProjectPeriodEnd,
        String status,
        String gms,
        String gmo,
        String po,
        String pao) {
}
