package gov.pam.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CarryoverAlertsReport(Tile tile, String alertFilter, List<Row> rows) {

    public record TrendPoint(String period, int count) {}

    public record Tile(String title, int grantsWithAvailableCarryover, List<TrendPoint> trend,
                       BigDecimal remainingAmountTotal, BigDecimal remainingPercentOfAuthorized) {}

    public record Row(String fain, List<String> alerts, String recipient, LocalDate projectPeriodStart,
                      LocalDate projectPeriodEnd, long daysUntilProjectPeriodEnd, BigDecimal remainingAmount,
                      String status, String gms, String gmo, String po, String pao) {}
}
