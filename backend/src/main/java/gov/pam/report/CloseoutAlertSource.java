package gov.pam.report;

import java.util.List;

/** Supplies alert rows (GMPA_ALERT) and tile metrics (GMPA_METRIC) for the report. */
public interface CloseoutAlertSource {

    /** Rows carrying any of the given alert codes. */
    List<CloseoutAlertRow> findRows(List<String> alertCodes);

    /** Tile values: {current, previous} for the tile key, or null when unavailable. */
    int[] metric(String tileKey);
}
