package cn.edu.swu.rbac.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class ApiResponse<T> {
    private Boolean success;
    private int code;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(String message, T data){
        return ApiResponse.<T> builder()
                .success(true)
                .code(200)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> badRequest(String message){
        return ApiResponse.<T> builder()
                .success(false)
                .code(400)
                .message(message)
                .build();
    }

    public static <T> ApiResponse<T> notFound(String message){
        return ApiResponse.<T> builder()
                .success(false)
                .code(404)
                .message(message)
                .build();
    }

    public static <T> ApiResponse<T> serverError(String message){
        return ApiResponse.<T> builder()
                .success(false)
                .code(500)
                .message(message)
                .build();
    }

    public static <T> ApiResponse<T> error(int code, String message){
        return ApiResponse.<T> builder()
                .success(false)
                .code(code)
                .message(message)
                .build();
    }

}
