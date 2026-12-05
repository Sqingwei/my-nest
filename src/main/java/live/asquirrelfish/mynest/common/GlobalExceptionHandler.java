package live.asquirrelfish.mynest.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理：把所有异常统一转成 Result 返回给前端。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 参数/业务校验异常（IllegalArgumentException） */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgument(IllegalArgumentException e) {
        return Result.fail(e.getMessage());
    }

    /** 业务异常（带状态码：401 未登录、403 无权限、423 账号锁定等；可携带 data） */
    @ExceptionHandler(BizException.class)
    public Result<Object> handleBiz(BizException e) {
        return Result.fail(e.getCode(), e.getMessage(), e.getData());
    }

    /** 请求体 JSON 解析失败（参数缺失、格式错误等） */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleNotReadable(HttpMessageNotReadableException e) {
        return Result.fail(400, "请求参数格式错误");
    }

    /** 兜底：其它未预期异常，返回通用提示，完整堆栈只打日志、不泄露给前端 */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail(500, "系统繁忙，请稍后再试");
    }
}
