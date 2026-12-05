package live.asquirrelfish.mynest.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户登录日志实体，对应表 user_login_log
 */
@Data
public class UserLoginLog {

    /** 日志ID（UUID，主键） */
    private String id;

    /** 用户ID（user.id，用户不存在时为 null） */
    private Long userId;

    /** 登录时输入的账号（邮箱） */
    private String account;

    /** 登录方式：1手机 2邮箱 */
    private Integer loginType;

    /** 结果：1成功 0失败 */
    private Integer result;

    /** 失败原因 */
    private String failReason;

    /** 登录IP */
    private String ip;

    /** 登录时间 */
    private LocalDateTime createTime;
}
