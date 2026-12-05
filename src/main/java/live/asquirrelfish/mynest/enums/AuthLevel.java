package live.asquirrelfish.mynest.enums;

/**
 * 接口权限等级：数字越小越尊贵（对齐 User.userLevel：1亲密 2朋友 3外部）。
 * 校验规则：user.userLevel <= minLevel 即放行。
 */
public enum AuthLevel {

    /** 全部登录用户（外部用户及以上） */
    ALL(3),

    /** 亲密 + 朋友（朋友及以上） */
    FRIEND(2),

    /** 仅亲密用户 */
    INTIMATE(1);

    private final int minLevel;

    AuthLevel(int minLevel) {
        this.minLevel = minLevel;
    }

    public int getMinLevel() {
        return minLevel;
    }
}
