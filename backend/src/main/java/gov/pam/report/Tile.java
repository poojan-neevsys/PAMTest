package gov.pam.report;

/** A report tile: current value and the change versus the previous period (trend). */
public record Tile(String key, String label, int value, int trend) {
}
