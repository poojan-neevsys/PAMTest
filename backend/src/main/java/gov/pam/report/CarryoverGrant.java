package gov.pam.report;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Grant with an active Carryover Available alert (BR-ALR-20), as read from the alert/metric data. */
public record CarryoverGrant(String fain, String recipient, LocalDate projectPeriodStart,
                             LocalDate projectPeriodEnd, BigDecimal authorizedAmount,
                             BigDecimal remainingAmount, String status, String gms, String gmo,
                             String po, String pao) {}
