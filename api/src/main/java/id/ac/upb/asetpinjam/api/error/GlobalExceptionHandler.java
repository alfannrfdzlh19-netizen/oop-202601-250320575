package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tanganiTidakDitemukan(
            AsetTidakDitemukanException exception) {
        KesalahanApi kesalahan = new KesalahanApi(
                404, exception.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(kesalahan);
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> tanganiSudahAda(
            AsetSudahAdaException exception) {
        KesalahanApi kesalahan = new KesalahanApi(
                409, exception.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(kesalahan);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> tanganiArgumen(
            IllegalArgumentException exception) {
        KesalahanApi kesalahan = new KesalahanApi(
                400, exception.getMessage(), Map.of());
        return ResponseEntity.badRequest().body(kesalahan);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> tanganiValidasi(
            MethodArgumentNotValidException exception) {
        Map<String, String> kesalahanField = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error -> kesalahanField.put(
                error.getField(),
                error.getDefaultMessage()));

        KesalahanApi kesalahan = new KesalahanApi(
                400, "Data tidak valid", kesalahanField);
        return ResponseEntity.badRequest().body(kesalahan);
    }
}
