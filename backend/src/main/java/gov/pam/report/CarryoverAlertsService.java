package gov.pam.report;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CarryoverAlertsService {
    public static final String CARRYOVER_AVAILABLE = "Carryover Available";

    private final CarryoverRepository repository;

    public CarryoverAlertsService(CarryoverRepository repository) {
        this.repository = repository;
    }

    // ST-002 AC1/AC2: tile with trend and remaining total ($ and % of authorized); grid rows.
    public CarryoverAlertsReport build(LocalDate today) {
        List<CarryoverGrant> grants = repository.findGrantsWithCarryoverAlert();
        BigDecimal remaining = BigDecimal.ZERO;
        BigDecimal authorized = BigDecimal.ZERO;
        List<CarryoverAlertsReport.Row> rows = new ArrayList<>();
        for (CarryoverGrant g : grants) {
            remaining = remaining.add(nz(g.remainingAmount()));
            authorized = authorized.add(nz(g.authorizedAmount()));
            rows.add(new CarryoverAlertsReport.Row(g.fain(), List.of(CARRYOVER_AVAILABLE), g.recipient(),
                    g.projectPeriodStart(), g.projectPeriodEnd(),
                    ChronoUnit.DAYS.between(today, g.projectPeriodEnd()), g.remainingAmount(),
                    g.status(), g.gms(), g.gmo(), g.po(), g.pao()));
        }
        BigDecimal pct = authorized.signum() == 0 ? BigDecimal.ZERO
                : remaining.multiply(BigDecimal.valueOf(100)).divide(authorized, 2, RoundingMode.HALF_UP);
        List<CarryoverAlertsReport.TrendPoint> trend = repository.carryoverTrend().entrySet().stream()
                .map(e -> new CarryoverAlertsReport.TrendPoint(e.getKey(), e.getValue())).toList();
        var tile = new CarryoverAlertsReport.Tile("Grants with Available Carryover", grants.size(), trend,
                remaining, pct);
        return new CarryoverAlertsReport(tile, CARRYOVER_AVAILABLE, rows);
    }

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
