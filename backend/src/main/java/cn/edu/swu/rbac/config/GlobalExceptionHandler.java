package cn.edu.swu.rbac.config;


import cn.edu.swu.rbac.common.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    //非法参数异常
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(IllegalArgumentException ex){
        log.error("Illegal argument:{}", ex.getMessage());//"{}"为占位符,没有则不会打印错误提示
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.badRequest(ex.getMessage()));
    }

    //非法状态异常处理
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalStateException(IllegalStateException ex){
        log.error("Illegal status{}", ex.getMessage());
        return ResponseEntity
                .status((HttpStatus.INTERNAL_SERVER_ERROR))
                .body(ApiResponse.serverError(ex.getMessage()));
    }

    //其他所有未捕获的异常
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleException(Exception ex){
        log.error("Unexcepted error{}", ex.getMessage());
        return ResponseEntity
                .status((HttpStatus.INTERNAL_SERVER_ERROR))
                .body(ApiResponse.serverError("服务器内部错误"));
    }


}
