package com.taskflow.exception;
import lombok.Getter;
import org.springframework.http.HttpStatus;
@Getter
public class AppException extends RuntimeException {
    private final HttpStatus status;
    public AppException(String msg, HttpStatus status) { super(msg); this.status = status; }
    public static AppException notFound(String m)  { return new AppException(m, HttpStatus.NOT_FOUND); }
    public static AppException forbidden(String m) { return new AppException(m, HttpStatus.FORBIDDEN); }
    public static AppException conflict(String m)  { return new AppException(m, HttpStatus.CONFLICT); }
    public static AppException badRequest(String m){ return new AppException(m, HttpStatus.BAD_REQUEST); }
}
