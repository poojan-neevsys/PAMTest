package gov.pam.report;

import java.util.List;
import java.util.Map;

public interface CarryoverRepository {
    /** Grants currently carrying the Carryover Available alert. */
    List<CarryoverGrant> findGrantsWithCarryoverAlert();

    /** Trend of grants with available carryover: period label (ordered) to count. */
    Map<String, Integer> carryoverTrend();
}
