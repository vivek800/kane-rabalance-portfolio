package kane.rebalance.assig.exception;

import kane.rebalance.assig.dto.ApiResponse;
import kane.rebalance.assig.dto.ErrorCode;
import kane.rebalance.assig.support.CorrelationIdSupplier;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final CorrelationIdSupplier correlationIdSupplier;

    public GlobalExceptionHandler(CorrelationIdSupplier correlationIdSupplier) {
        this.correlationIdSupplier = correlationIdSupplier;
    }

    private String correlationId() {
        return correlationIdSupplier.get();
    }

     
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(
            MethodArgumentNotValidException ex
    ) {
        ErrorCode error = ErrorCode.VALIDATION_FAILED;

        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        e -> e.getField(),
                        e -> e.getDefaultMessage(),
                        (a, b) -> b
                ));

        ApiResponse<Object> response =
                ApiResponse.failure(
                        error.code(),
                        error.defaultMessage(),
                        fieldErrors,
                        correlationId()
                );

        return ResponseEntity.status(error.httpStatus()).body(response);
    }
     private ResponseEntity<ApiResponse<Object>> buildErrorResponse(
            ErrorCode error,
            Exception ex
    ) {
        ex.printStackTrace(); 

        ApiResponse<Object> response =
                ApiResponse.failure(
                        error.code(),
                        ex.getMessage(), 
                        Map.of(
                                "exception", ex.getClass().getSimpleName(),
                                "cause", ex.getCause() != null
                                        ? ex.getCause().toString()
                                        : "N/A"
                        ),
                        correlationId()
                );

        return ResponseEntity.status(error.httpStatus()).body(response);
    }

     
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusinessException(
            BusinessException ex
    ) {
        return buildErrorResponse(ex.getErrorCode(), ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(
            Exception ex
    ) {
        return buildErrorResponse(ErrorCode.INTERNAL_ERROR, ex);
    }
}
