package org.example.vitamincode04.exception;

import lombok.extern.slf4j.Slf4j;
import org.example.vitamincode04.dto.ApiResponse;
import org.mybatis.spring.MyBatisSystemException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class HandleException {

    // ===================== 4xx: LỖI TỪ PHÍA CLIENT =====================

    /** 400 - Lỗi nghiệp vụ do dữ liệu đầu vào không hợp lệ (ném ra từ Service) */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(BadRequestException e) {
        return build(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** 400 - Body JSON sai cú pháp hoặc sai kiểu dữ liệu (vd: "id": "abc") */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotReadable(HttpMessageNotReadableException e) {
        return build(HttpStatus.BAD_REQUEST, "Body JSON không hợp lệ hoặc sai kiểu dữ liệu");
    }

    /** 400 - Path variable / request param sai kiểu (vd: /api/roles/abc) */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return build(HttpStatus.BAD_REQUEST,
                "Tham số '" + e.getName() + "' có giá trị '" + e.getValue() + "' không hợp lệ");
    }

    /** 400 - Thiếu request param bắt buộc (@RequestParam required = true) */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParam(MissingServletRequestParameterException e) {
        return build(HttpStatus.BAD_REQUEST, "Thiếu tham số bắt buộc: " + e.getParameterName());
    }

    /** 400 - Thiếu path variable */
    @ExceptionHandler(MissingPathVariableException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingPathVariable(MissingPathVariableException e) {
        return build(HttpStatus.BAD_REQUEST, "Thiếu path variable: " + e.getVariableName());
    }

    /** 404 - Không tìm thấy bản ghi trong DB (ném ra từ Service) */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NotFoundException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** 404 - Gọi vào URL không tồn tại */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResource(NoResourceFoundException e) {
        return build(HttpStatus.NOT_FOUND, "Không tìm thấy đường dẫn: /" + e.getResourcePath());
    }

    /** 405 - Gọi sai HTTP method */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        return build(HttpStatus.METHOD_NOT_ALLOWED,
                "Method " + e.getMethod() + " không được hỗ trợ cho đường dẫn này");
    }

    /** 409 - Trùng dữ liệu với cột UNIQUE (vd: email đã tồn tại) */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateKey(DuplicateKeyException e) {
        log.warn("Duplicate key: {}", e.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, "Dữ liệu đã tồn tại (trùng giá trị duy nhất)");
    }

    /** 409 - Vi phạm ràng buộc DB: khoá ngoại, NOT NULL... (vd: xoá Role đang có User sử dụng) */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException e) {
        log.warn("Data integrity violation: {}", e.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT,
                "Vi phạm ràng buộc dữ liệu (khoá ngoại / thiếu dữ liệu bắt buộc)");
    }

    /** 415 - Sai Content-Type (vd: gửi text/plain thay vì application/json) */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMediaType(HttpMediaTypeNotSupportedException e) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Content-Type '" + e.getContentType() + "' không được hỗ trợ, hãy dùng application/json");
    }

    // ===================== 5xx: LỖI TỪ PHÍA SERVER =====================

    /** 500 - Lỗi truy vấn DB: sai câu SQL, sai tên cột, mất kết nối DB... */
    @ExceptionHandler({MyBatisSystemException.class, DataAccessException.class})
    public ResponseEntity<ApiResponse<Void>> handleDatabase(Exception e) {
        log.error("Database error", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi truy vấn cơ sở dữ liệu");
    }

    /** 500 - Mọi lỗi còn lại chưa được xử lý ở trên */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleOther(Exception e) {
        log.error("Unhandled exception", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống: " + e.getMessage());
    }


    private ResponseEntity<ApiResponse<Void>> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ApiResponse.error(status.value(), message));
    }
}
