package library;

import java.util.*;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

class Problem extends RuntimeException {
    final int code;
    final String field;
    Problem(int code, String message, String field) {
        super(message);
        this.code=code;
        this.field=field;
    }
}

@RestControllerAdvice
public class ApiErrors {
    record ErrorBody(int status,String message,Map<String,String> fields) {}
    private ResponseEntity<ErrorBody> error(int code,String message,Map<String,String> fields) {
        return ResponseEntity.status(code).body(new ErrorBody(code,message,fields));
    }

    @ExceptionHandler(Problem.class)
    ResponseEntity<ErrorBody> business(Problem e) {
        return error(e.code,e.getMessage(),e.field==null?Map.of():Map.of(e.field,e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorBody> validation(MethodArgumentNotValidException e) {
        Map<String,String> fields=new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f->fields.putIfAbsent(f.getField(),f.getDefaultMessage()));
        return error(400,"Check the highlighted fields.",fields);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorBody> invalidBody(HttpMessageNotReadableException e) {
        if (e.getCause() instanceof UnrecognizedPropertyException)
            return error(400,"Remove unexpected fields from the request.",Map.of());
        if (e.getCause() instanceof MismatchedInputException issue && !issue.getPath().isEmpty()) {
            String field=issue.getPath().get(0).getFieldName();
            if (field!=null) {
                String hint=switch (field) {
                    case "bookId","copyId","memberId" -> "Choose a valid record using its numeric ID.";
                    case "damaged" -> "Use true or false for the damage flag.";
                    case "publicationYear" -> "Enter a whole publication year.";
                    case "issueDate","joinDate","dueDate","reservationDate","expiryDate" ->
                        "Enter a valid date in YYYY-MM-DD format.";
                    default -> "Enter text for this field.";
                };
                return error(400,hint,Map.of(field,hint));
            }
        }
        return error(400,"Send a valid JSON object with the required fields.",Map.of());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class,
                       MissingServletRequestParameterException.class})
    ResponseEntity<ErrorBody> badRequest(Exception e) {
        return error(400,"Check JSON fields, numeric IDs and dates (YYYY-MM-DD).",Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorBody> conflict(DataIntegrityViolationException e) {
        String detail=String.valueOf(e.getMostSpecificCause().getMessage());
        for(String key:List.of("isbn","membership_number","email","accession_number","loan_number")) {
            if(detail.contains(key) && detail.contains("Duplicate")) {
                String field=java.util.regex.Pattern.compile("_([a-z])").matcher(key).replaceAll(m->m.group(1).toUpperCase());
                return error(409,field+" already exists.",Map.of(field,"Already in use"));
            }
        }
        return error(409,"Duplicate identifier or linked record prevents this change.",Map.of());
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    ResponseEntity<ErrorBody> busy(Exception e) {
        return error(409,"Concurrent change. Refresh and retry.",Map.of());
    }
}
