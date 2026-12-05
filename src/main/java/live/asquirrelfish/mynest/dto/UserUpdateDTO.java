package live.asquirrelfish.mynest.dto;

import lombok.Data;

/**
 * 用户资料更新请求参数（前端传哪个字段就更新哪个字段）
 */
@Data
public class UserUpdateDTO {

    /** 用户名（可选） */
    private String username;

    /** 邮箱（可选） */
    private String email;

    /** 手机号（可选） */
    private String phone;

    /** 邮箱验证码（更换邮箱时必填） */
    private String code;
}
