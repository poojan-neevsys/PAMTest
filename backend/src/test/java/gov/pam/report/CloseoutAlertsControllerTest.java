package gov.pam.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class CloseoutAlertsControllerTest {

    @Test
    void returnsConfiguredTilesFilterAndRows() {
        CloseoutAlertRow row = new CloseoutAlertRow(
                "FAIN-1", List.of("BR-ALR-21"), "Recipient", "Budget", "Project", 12,
                "Open", "GMS", "GMO", "PO", "PAO");
        CloseoutAlertSource source = new CloseoutAlertSource() {
            @Override
            public List<CloseoutAlertRow> findRows(List<String> alertCodes) {
                assertEquals(List.of("BR-ALR-21", "BR-ALR-22", "BR-ALR-23"), alertCodes);
                return List.of(row);
            }

            @Override
            public int[] metric(String tileKey) {
                return switch (tileKey) {
                    case "readyCloseouts" -> new int[] {8, 5};
                    case "closeoutPeriods" -> new int[] {6, 4};
                    case "pastDueCloseouts" -> new int[] {3, 7};
                    default -> throw new IllegalArgumentException(tileKey);
                };
            }
        };

        CloseoutAlertsReport report = new CloseoutAlertsController(source).closeoutAlerts();

        assertEquals(3, report.tiles().size());
        assertEquals("Grants with Ready Closeouts", report.tiles().get(0).label());
        assertEquals(8, report.tiles().get(0).value());
        assertEquals(3, report.tiles().get(0).trend());
        assertEquals("Closeout Periods", report.tiles().get(1).label());
        assertEquals(2, report.tiles().get(1).trend());
        assertEquals("Past Due Closeouts", report.tiles().get(2).label());
        assertEquals(-4, report.tiles().get(2).trend());
        assertEquals(List.of("BR-ALR-21", "BR-ALR-22", "BR-ALR-23"), report.alertFilter());
        assertEquals(1, report.rows().size());
        assertEquals("FAIN-1", report.rows().get(0).fain());
        assertTrue(report.rows().get(0).alerts().contains("BR-ALR-21"));
    }
}
