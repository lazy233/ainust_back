package org.example.ainust.common;

/**
 * 统一响应结果类
 * 所有接口都返回这个格式
 */
public class Result<T> {
    private int code;        // 状态码：200成功，400客户端错误，401未授权，500服务器错误
    private String message;  // 消息提示
    private T data;          // 数据（泛型，可以是任何类型）
    
    // 私有构造函数，防止直接 new
    private Result() {}
    
    // 成功响应（有数据）
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }
    
    // 成功响应（自定义消息）
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }
    
    // 失败响应
    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(null);
        return result;
    }
    
    // 客户端错误（400）
    public static <T> Result<T> badRequest(String message) {
        return error(400, message);
    }
    
    // 未授权（401）
    public static <T> Result<T> unauthorized(String message) {
        return error(401, message);
    }
    
    // 服务器错误（500）
    public static <T> Result<T> serverError(String message) {
        return error(500, message);
    }
    
    // Getter 和 Setter（需要全部生成）
    public int getCode() {
        return code;
    }
    
    public void setCode(int code) {
        this.code = code;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public T getData() {
        return data;
    }
    
    public void setData(T data) {
        this.data = data;
    }
}