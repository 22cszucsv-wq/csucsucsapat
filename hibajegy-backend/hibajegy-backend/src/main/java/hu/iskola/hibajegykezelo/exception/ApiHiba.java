package hu.iskola.hibajegykezelo.exception;

import org.springframework.http.HttpStatus;

public class ApiHiba extends RuntimeException {
    private final HttpStatus status;

    public ApiHiba(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
