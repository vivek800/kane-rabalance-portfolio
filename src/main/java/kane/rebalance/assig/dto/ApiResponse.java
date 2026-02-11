package kane.rebalance.assig.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.time.LocalDateTime;

@JsonPropertyOrder({
        "success",
        "code",
        "message",
        "correlationId",
        "timestamp",
        "version",
        "data",
        "metadata",
        "errors"
})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private String code;
    private String message;

    @JsonProperty("correlationId")
    private String traceId;

    private LocalDateTime timestamp;
    private String version = "v1";
    private T data;
    private Object metadata;
    private Object errors;

    public ApiResponse(boolean success, String code, String message, T data) {
        this.success = success;
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public ApiResponse(boolean success, String code, String message, T data, String traceId) {
        this(success, code, message, data);
        this.traceId = traceId;
    }

    public static <T> ApiResponse<T> success(
            String code,
            String message,
            T data,
            String traceId
    ) {
        return new ApiResponse<>(true, code, message, data, traceId);
    }

    public static ApiResponse<Object> failure(
            String code,
            String message,
            Object errors,
            String traceId
    ) {
        ApiResponse<Object> response =
                new ApiResponse<>(false, code, message, null, traceId);
        response.setErrors(errors);
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    
    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Object getMetadata() {
        return metadata;
    }

    public void setMetadata(Object metadata) {
        this.metadata = metadata;
    }

    public Object getErrors() {
        return errors;
    }

    public void setErrors(Object errors) {
        this.errors = errors;
    }
}
