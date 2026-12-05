package live.asquirrelfish.mynest.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，对应表 user
 */
@Data
public class User {

    /** 用户ID（自增主键） */
    private Long id;

    /** 全局用户ID（简称 gid）= UUID32 + 用户名编码前6位 */
    private String globalId;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 密码哈希（BCrypt） */
    private String password;

    /** 用户名 */
    private String username;

    /** 头像URL */
    private String avatar;

    /** 用户等级：1亲密用户 2朋友用户 3外部用户 */
    private Integer userLevel;

    /** 账号状态：1正常 0禁用 2锁定 */
    private Integer status;

    /** 注册IP */
    private String registerIp;

    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;

    /** 最后登录IP */
    private String lastLoginIp;

    /** 锁定截止时间 */
    private LocalDateTime lockUntil;

    /** 密码最后修改时间 */
    private LocalDateTime passwordUpdateTime;

    /** 创建者 */
    private String creator;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 软删除：0正常 1已删除 */
    private Integer deleted;
}
