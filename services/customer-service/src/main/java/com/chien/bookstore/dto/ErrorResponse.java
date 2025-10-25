package com.chien.bookstore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {
    private LocalDateTime timestamp;   // Thời điểm xảy ra lỗi
    private int status;                // Mã HTTP status
    private String error;              // Tên lỗi (ví dụ: Conflict, Bad Request)
    private String message;            // Thông báo thân thiện cho người dùng
    private String debugMessage;       // Thông tin chi tiết cho dev (ẩn với FE nếu cần)
}
