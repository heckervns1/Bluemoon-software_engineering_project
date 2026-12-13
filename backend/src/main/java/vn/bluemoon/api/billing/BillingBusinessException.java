package vn.bluemoon.api.billing;

import org.springframework.http.HttpStatus;

public class BillingBusinessException extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    public BillingBusinessException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}