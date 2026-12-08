package gov.pam.report;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CarryoverAlertsServiceTest {
    @Test
    void buildAggregatesAmountsAndCreatesAlertRows() {
        LocalDate today = LocalDate.of(2026, 4, 10);
        CarryoverGrant grant = new CarryoverGrant(
                "FAIN-1", "Recipient", LocalDate.of(2025, 1, 1), LocalDate.of(2026, 4, 20),
                new BigDecimal("200.00"), new BigDecimal("50.00"), "Active",
                "GMS", "GMO", "PO", "PAO");
        CarryoverAlertsService service = new CarryoverAlertsService(new CarryoverRepository() {
            @Override
            public List<CarryoverGrant> findGrantsWithCarryoverAlert() {
                return List.of(grant);
            }

            @Override
            public Map<String, Integer> carryoverTrend() {
                return Map.of("2026-Q1", 1);
            }
        });

        CarryoverAlertsReport report = service.build(today);

        assertEquals(1, report.tile().grantsWithAvailableCarryover());
        assertEquals(0, report.tile().remainingAmountTotal().compareTo(new BigDecimal("50.00")));
        assertEquals(0, report.tile().remainingPercentOfAuthorized().compareTo(new BigDecimal("25.00")));
        assertEquals("2026-Q1", report.tile().trend().get(0).period());
        assertEquals(1, report.tile().trend().get(0).count());
        assertEquals("Carryover Available", report.alertFilter());
        assertEquals(10, report.rows().get(0).daysUntilProjectPeriodEnd());
        assertEquals(List.of("Carryover Available"), report.rows().get(0).alerts());
    }

    @Test
    void buildUsesZeroPercentageWhenAuthorizedTotalIsZero() {
        CarryoverGrant grant = new CarryoverGrant(
                "FAIN-2", "Recipient", LocalDate.of(2025, 1, 1), LocalDate.of(2026, 4, 20),
                BigDecimal.ZERO, new BigDecimal("12.00"), "Active", "GMS", "GMO", "PO", "PAO");
        CarryoverAlertsService service = new CarryoverAlertsService(new CarryoverRepository() {
            @Override
            public List<CarryoverGrant> findGrantsWithCarryoverAlert() {
                return List.of(grant);
            }

            @Override
            public Map<String, Integer> carryoverTrend() {
                return Map.of();
            }
        });

        CarryoverAlertsReport report = service.build(LocalDate.of(2026, 4, 10));

        assertEquals(0, report.tile().remainingPercentOfAuthorized().compareTo(BigDecimal.ZERO));
    }
}
