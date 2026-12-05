package live.asquirrelfish.mynest.common;

import lombok.Data;

/**
 * 统一返回体
 *
 * @param <T> 数据类型
 */
@Data
public class Result<T> {

    /** 状态码：0 成功，非 0 失败 */
    private Integer code;

    /** 提示信息 */
    private String message;

    /** 数据 */
    private T data;

    public Result() {
    }

    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /** 成功（无数据） */
    public static <T> Result<T> success() {
        return new Result<>(0, "ok", null);
    }

    /** 成功（带数据） */
    public static <T> Result<T> success(T data) {
        return new Result<>(0, "ok", data);
    }

    /** 失败（默认状态码 1） */
    public static <T> Result<T> fail(String message) {
        return new Result<>(1, message, null);
    }

    /** 失败（自定义状态码） */
    public static <T> Result<T> fail(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    /** 失败（自定义状态码 + 数据） */
    public static <T> Result<T> fail(Integer code, String message, T data) {
        return new Result<>(code, message, data);
    }
}
