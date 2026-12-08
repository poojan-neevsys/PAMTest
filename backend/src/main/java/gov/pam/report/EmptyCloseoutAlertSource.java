package gov.pam.report;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Error helper for the report (name kept for compatibility); it no longer supplies data. */
final class EmptyCloseoutAlertSource {

    private EmptyCloseoutAlertSource() {
    }

    static ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Report data is unavailable.");
    }
}
