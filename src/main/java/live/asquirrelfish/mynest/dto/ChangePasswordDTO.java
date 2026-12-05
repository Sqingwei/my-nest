package live.asquirrelfish.mynest.dto;

import lombok.Data;

/**
 * 修改密码请求参数（邮箱验证码方式）
 */
@Data
public class ChangePasswordDTO {

    /** 邮箱 */
    private String email;

    /** 邮箱验证码 */
    private String code;

    /** 新密码 */
    private String newPassword;
}
