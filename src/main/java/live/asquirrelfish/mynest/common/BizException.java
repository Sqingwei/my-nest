package live.asquirrelfish.mynest.common;

/**
 * 业务异常：带状态码，用于区分 401 未登录 / 403 无权限 / 423 账号锁定等场景。
 * 可选携带 data（如账号锁定的剩余解锁秒数）。
 */
public class BizException extends RuntimeException {

    private final int code;

    /** 附加数据（如剩余解锁秒数） */
    private final Object data;

    public BizException(int code, String message) {
        this(code, message, null);
    }

    public BizException(int code, String message, Object data) {
        super(message);
        this.code = code;
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public Object getData() {
        return data;
    }
}
