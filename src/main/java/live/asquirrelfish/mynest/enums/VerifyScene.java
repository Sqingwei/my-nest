package live.asquirrelfish.mynest.enums;

import lombok.Getter;

/**
 * 验证码场景枚举。
 * code 用于 Redis key 与接口入参；label 用于中文展示（如邮件主题「注册验证码」）。
 * 后续新增场景时，在这里加一个枚举值即可。
 */
@Getter
public enum VerifyScene {

    REGISTER("register", "注册"),
    LOGIN("login", "登录"),
    RESET_PASSWORD("reset_password", "重置密码"),
    CHANGE_EMAIL("change_email", "更换邮箱");


    /** 场景编码（Redis key 与前端传入值） */
    private final String code;

    /** 场景中文名 */
    private final String label;

    VerifyScene(String code, String label) {
        this.code = code;
        this.label = label;
    }

    /**
     * 根据 code 查找枚举，未匹配到返回 null。
     */
    public static VerifyScene fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (VerifyScene scene : values()) {
            if (scene.code.equals(code)) {
                return scene;
            }
        }
        return null;
    }
}
