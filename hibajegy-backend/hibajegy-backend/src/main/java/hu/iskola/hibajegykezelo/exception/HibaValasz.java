package hu.iskola.hibajegykezelo.exception;

public class HibaValasz {
    private final String message;

    public HibaValasz(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
