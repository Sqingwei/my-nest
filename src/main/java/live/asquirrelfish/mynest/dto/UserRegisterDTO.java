package live.asquirrelfish.mynest.dto;

import lombok.Data;

/**
 * 用户注册请求参数（客户端传来的数据）
 */
@Data
public class UserRegisterDTO {

    /** 手机号（与邮箱至少填一个） */
    private String phone;

    /** 邮箱（与手机号至少填一个） */
    private String email;

    /** 邮箱验证码（填了邮箱时必填） */
    private String code;

    /** 密码（必填） */
    private String password;

    /** 用户名（必填，唯一，用于生成 global_id 及展示） */
    private String username;
}
