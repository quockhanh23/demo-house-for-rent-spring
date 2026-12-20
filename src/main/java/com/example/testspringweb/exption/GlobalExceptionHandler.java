package com.example.testspringweb.exption;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidException.class)
    public ResponseEntity<Object> handleInvalidException(InvalidException invalidException, WebRequest webRequest) {
        ErrorMessage errorMessage = new ErrorMessage();
        errorMessage.setStatusCode(HttpStatus.BAD_REQUEST.value());
        errorMessage.setMessage(invalidException.getMessage());
        errorMessage.setFieldError(invalidException.getItems());
        invalidException.printStackTrace();
        errorMessage.setDescription(webRequest.getDescription(false));
        return new ResponseEntity<>(errorMessage, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Object> handleMaxUploadSize(MaxUploadSizeExceededException exception, WebRequest webRequest) {
        return badRequest("Ảnh vượt quá dung lượng cho phép (tối đa 3MB)", webRequest);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Object> handleMissingParameter(MissingServletRequestParameterException exception, WebRequest webRequest) {
        return badRequest("Thiếu tham số: " + exception.getParameterName(), webRequest);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Object> handleTypeMismatch(MethodArgumentTypeMismatchException exception, WebRequest webRequest) {
        return badRequest("Giá trị không hợp lệ cho tham số: " + exception.getName(), webRequest);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleNotReadable(HttpMessageNotReadableException exception, WebRequest webRequest) {
        return badRequest("Dữ liệu gửi lên không đúng định dạng", webRequest);
    }

    // Lỗi của dịch vụ bên ngoài: báo rõ cho người dùng, log WARN một dòng (không cần stack trace)
    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<Object> handleExternalService(ExternalServiceException exception, WebRequest webRequest) {
        log.warn("{}: {} ({})", exception.getMessage(), webRequest.getDescription(false),
                exception.getCause() != null ? exception.getCause().getMessage() : "");
        ErrorMessage errorMessage = new ErrorMessage();
        errorMessage.setStatusCode(HttpStatus.BAD_GATEWAY.value());
        errorMessage.setMessage(exception.getMessage());
        errorMessage.setDescription(webRequest.getDescription(false));
        return new ResponseEntity<>(errorMessage, HttpStatus.BAD_GATEWAY);
    }

    /** Lỗi do dữ liệu người dùng gửi lên: trả 400 kèm thông điệp rõ, chỉ ghi log mức WARN */
    private ResponseEntity<Object> badRequest(String message, WebRequest webRequest) {
        log.warn("{}: {}", message, webRequest.getDescription(false));
        ErrorMessage errorMessage = new ErrorMessage();
        errorMessage.setStatusCode(HttpStatus.BAD_REQUEST.value());
        errorMessage.setMessage(message);
        errorMessage.setDescription(webRequest.getDescription(false));
        return new ResponseEntity<>(errorMessage, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleException(Exception exception, WebRequest webRequest) {
        ErrorMessage errorMessage = new ErrorMessage();
        errorMessage.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        // Chi tiết (có thể chứa câu SQL) chỉ ghi vào log, không trả về cho người dùng
        errorMessage.setMessage("Hệ thống gặp lỗi, vui lòng thử lại sau");
        log.error("Lỗi không mong muốn: {}", webRequest.getDescription(false), exception);
        errorMessage.setDescription(webRequest.getDescription(false));
        return new ResponseEntity<>(errorMessage, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
