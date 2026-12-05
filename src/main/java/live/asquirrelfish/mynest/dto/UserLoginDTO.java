package live.asquirrelfish.mynest.dto;

import lombok.Data;

/**
 * 登录请求参数
 */
@Data
public class UserLoginDTO {

    /** 邮箱（登录账号） */
    private String email;

    /** 密码 */
    private String password;

    /** 记住我：1=记住（发 30 天 rememberToken），2 或空=不记住 */
    private Integer rememberMe;
}
