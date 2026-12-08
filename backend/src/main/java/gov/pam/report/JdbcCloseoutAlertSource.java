package gov.pam.report;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Reads GMPA_ALERT rows and GMPA_METRIC tile values from SQL Server.
 * Column names are an assumption: the story does not specify the schema.
 */
@Component
public class JdbcCloseoutAlertSource implements CloseoutAlertSource {

    private final JdbcTemplate jdbc;

    public JdbcCloseoutAlertSource(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<CloseoutAlertRow> findRows(List<String> alertCodes) {
        if (alertCodes.isEmpty()) {
            return List.of();
        }
        String placeholders = String.join(",", alertCodes.stream().map(c -> "?").toList());
        String sql = "SELECT FAIN, ALERT_CODE, RECIPIENT, BUDGET_PERIOD, PROJECT_PERIOD, "
                + "DATEDIFF(day, CAST(GETDATE() AS date), PROJECT_PERIOD_END_DATE) AS DAYS_LEFT, "
                + "STATUS, GMS, GMO, PO, PAO FROM GMPA_ALERT WHERE ALERT_CODE IN (" + placeholders
                + ") ORDER BY FAIN, ALERT_CODE";
        // Placeholders only; alert codes are bound as parameters.
        Map<String, CloseoutAlertRow> byFain = new LinkedHashMap<>();
        jdbc.query(sql, rs -> {
            String fain = rs.getString("FAIN");
            String code = rs.getString("ALERT_CODE");
            CloseoutAlertRow existing = byFain.get(fain);
            if (existing != null) {
                existing.alerts().add(code);
                return;
            }
            int days = rs.getInt("DAYS_LEFT");
            Integer daysObj = rs.wasNull() ? null : days;
            List<String> alerts = new ArrayList<>();
            alerts.add(code);
            byFain.put(fain, new CloseoutAlertRow(fain, alerts, rs.getString("RECIPIENT"),
                    rs.getString("BUDGET_PERIOD"), rs.getString("PROJECT_PERIOD"), daysObj,
                    rs.getString("STATUS"), rs.getString("GMS"), rs.getString("GMO"),
                    rs.getString("PO"), rs.getString("PAO")));
        }, alertCodes.toArray());
        return new ArrayList<>(byFain.values());
    }

    @Override
    public int[] metric(String tileKey) {
        List<int[]> r = jdbc.query(
                "SELECT CURRENT_VALUE, PREVIOUS_VALUE FROM GMPA_METRIC WHERE METRIC_KEY = ?",
                (rs, i) -> new int[] {rs.getInt(1), rs.getInt(2)}, tileKey);
        return r.isEmpty() ? null : r.get(0);
    }
}
