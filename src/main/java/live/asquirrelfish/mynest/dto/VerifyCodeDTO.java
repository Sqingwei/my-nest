package live.asquirrelfish.mynest.dto;

import lombok.Data;

/**
 * 发送邮箱验证码请求参数
 */
@Data
public class VerifyCodeDTO {

    /** 邮箱（必填） */
    private String email;

    /** 场景：register / login / reset_password 等，默认 register */
    private String scene = "register";
}
