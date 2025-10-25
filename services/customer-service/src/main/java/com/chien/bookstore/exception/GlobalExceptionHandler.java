package com.chien.bookstore.exception;

import com.chien.bookstore.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    // ✅ Xử lý lỗi trùng dữ liệu (unique constraint)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        String userMessage = "Dữ liệu bị trùng lặp hoặc vi phạm ràng buộc.";
        String rawMsg = ex.getMostSpecificCause().getMessage().toLowerCase();

        // Logging chi tiết cho dev
        log.error("❌ [DataIntegrityViolationException] {}", rawMsg, ex);

        if (rawMsg.contains("profile_phone_number_key")) {
            userMessage = "Số điện thoại đã tồn tại trong hệ thống!";
        } else if (rawMsg.contains("users_email_key")) {
            userMessage = "Email người dùng đã tồn tại!";
        } else if (rawMsg.contains("profile_user_id_key")) {
            userMessage = "Profile cho user này đã tồn tại!";
        } else if (rawMsg.contains("unique")) {
            userMessage = "Một trường duy nhất (unique) bị trùng!";
        }

        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .error("Conflict")
                .message(userMessage)
                .debugMessage(ex.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    // ✅ Xử lý lỗi validate dữ liệu đầu vào
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationError(MethodArgumentNotValidException ex) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        log.warn("⚠️ [ValidationError] {}", details);

        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Validation Failed")
                .message("Dữ liệu không hợp lệ! Vui lòng kiểm tra lại.")
                .debugMessage(details)
                .build();

        return ResponseEntity.badRequest().body(error);
    }

    // ✅ Xử lý các RuntimeException thông thường
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex) {
        log.error("💥 [RuntimeException] {}", ex.getMessage(), ex);

        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Bad Request")
                .message(ex.getMessage())
                .debugMessage(ex.toString())
                .build();

        return ResponseEntity.badRequest().body(error);
    }

    // ✅ Xử lý các Exception chưa được bắt
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("🔥 [UnhandledException] {}", ex.getMessage(), ex);

        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Internal Server Error")
                .message("Đã có lỗi không xác định xảy ra, vui lòng thử lại sau!")
                .debugMessage(ex.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
