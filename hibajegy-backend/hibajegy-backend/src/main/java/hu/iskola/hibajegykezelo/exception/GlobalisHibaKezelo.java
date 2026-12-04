package hu.iskola.hibajegykezelo.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalisHibaKezelo {

    @ExceptionHandler(ApiHiba.class)
    public ResponseEntity<HibaValasz> apiHiba(ApiHiba hiba) {
        return ResponseEntity.status(hiba.getStatus())
                .body(new HibaValasz(hiba.getMessage()));
    }
}
