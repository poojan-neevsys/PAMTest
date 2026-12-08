package gov.pam.report;

import java.util.List;

public record CloseoutAlertsReport(
        List<Tile> tiles,
        List<String> alertFilter,
        List<CloseoutAlertRow> rows) {
}
