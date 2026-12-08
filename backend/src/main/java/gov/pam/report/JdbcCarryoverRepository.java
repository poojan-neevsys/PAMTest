package gov.pam.report;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Reads Carryover Available alerts (GMPA_ALERT) and their trend (GMPA_METRIC) from SQL Server. */
@Repository
public class JdbcCarryoverRepository implements CarryoverRepository {
    private static final String ALERT_CODE = "BR-ALR-20";
    private static final String METRIC_CODE = "CARRYOVER_AVAILABLE_GRANTS";

    private final JdbcTemplate jdbc;

    public JdbcCarryoverRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<CarryoverGrant> findGrantsWithCarryoverAlert() {
        return jdbc.query(
            "SELECT FAIN, RECIPIENT, PROJECT_PERIOD_START, PROJECT_PERIOD_END, AUTHORIZED_AMOUNT, "
                + "REMAINING_AMOUNT, STATUS, GMS, GMO, PO, PAO FROM GMPA_ALERT "
                + "WHERE ALERT_CODE = ? ORDER BY FAIN",
            (rs, i) -> new CarryoverGrant(
                rs.getString("FAIN"), rs.getString("RECIPIENT"),
                rs.getObject("PROJECT_PERIOD_START", java.time.LocalDate.class),
                rs.getObject("PROJECT_PERIOD_END", java.time.LocalDate.class),
                rs.getBigDecimal("AUTHORIZED_AMOUNT"), rs.getBigDecimal("REMAINING_AMOUNT"),
                rs.getString("STATUS"), rs.getString("GMS"), rs.getString("GMO"),
                rs.getString("PO"), rs.getString("PAO")),
            ALERT_CODE);
    }

    @Override
    public Map<String, Integer> carryoverTrend() {
        Map<String, Integer> trend = new LinkedHashMap<>();
        jdbc.query(
            "SELECT PERIOD_LABEL, METRIC_VALUE FROM GMPA_METRIC WHERE METRIC_CODE = ? ORDER BY PERIOD_DATE",
            rs -> {
                trend.put(rs.getString("PERIOD_LABEL"), rs.getInt("METRIC_VALUE"));
            },
            METRIC_CODE);
        return trend;
    }
}
