package gov.pam.report;

import java.util.List;
import java.util.Map;

/** Not a Spring bean any more: the running app uses JdbcCarryoverRepository. */
final class EmptyCarryoverRepository implements CarryoverRepository {
    @Override
    public List<CarryoverGrant> findGrantsWithCarryoverAlert() {
        return List.of();
    }

    @Override
    public Map<String, Integer> carryoverTrend() {
        return Map.of();
    }
}
