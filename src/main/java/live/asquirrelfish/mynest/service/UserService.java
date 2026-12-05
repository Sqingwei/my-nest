package live.asquirrelfish.mynest.service;

import live.asquirrelfish.mynest.dto.ChangePasswordDTO;
import live.asquirrelfish.mynest.dto.LoginResultDTO;
import live.asquirrelfish.mynest.dto.UserLoginDTO;
import live.asquirrelfish.mynest.dto.UserRegisterDTO;
import live.asquirrelfish.mynest.dto.UserUpdateDTO;

/**
 * 用户 Service
 */
public interface UserService {

    /**
     * 注册用户
     *
     * @param dto 客户端注册参数
     * @param ip  注册IP（服务端解析）
     * @return 生成的 global_id
     */
    String register(UserRegisterDTO dto, String ip);

    /**
     * 登录：校验邮箱密码，签发短期 uuzlToken；rememberMe=1 时再签发 30 天 rememberToken。
     */
    LoginResultDTO login(UserLoginDTO dto, String ip);

    /**
     * 续期：用 rememberToken 换发新的短期 uuzlToken（长期 token 不续期）。
     */
    String refresh(String globalId, String rememberToken);

    /**
     * 退出登录：删除该用户的短期和长期 token。
     */
    void logout(String globalId);

    /**
     * 更新用户资料（用户名/邮箱/手机号，传哪个更新哪个）
     *
     * @param dto      更新字段（非空字段才更新）
     * @param globalId 当前登录用户 ID
     */
    void update(UserUpdateDTO dto, String globalId);

    /**
     * 修改密码（邮箱验证码校验通过后重置密码）
     */
    void changePassword(ChangePasswordDTO dto);
}
