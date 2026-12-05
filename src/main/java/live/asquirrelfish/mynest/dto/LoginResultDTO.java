package live.asquirrelfish.mynest.dto;

import lombok.Data;

/**
 * 登录返回的令牌信息
 */
@Data
public class LoginResultDTO {

    /** 全局用户 ID（后续请求放 header / cookie「globalid」） */
    private String globalId;

    /** 短期 token（uuzlToken），2 小时有效 */
    private String uuzlToken;

    /** 长期 token（rememberToken），仅「记住我」时返回，30 天有效 */
    private String rememberToken;
}
