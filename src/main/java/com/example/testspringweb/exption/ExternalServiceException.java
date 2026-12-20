package com.example.testspringweb.exption;

/** Dịch vụ bên ngoài (vd imgbb) lỗi hoặc không truy cập được: không phải lỗi của người dùng hay của hệ thống. */
public class ExternalServiceException extends RuntimeException {

    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
