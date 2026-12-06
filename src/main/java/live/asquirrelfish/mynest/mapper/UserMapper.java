package live.asquirrelfish.mynest.mapper;

import live.asquirrelfish.mynest.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 用户 Mapper
 */
@Mapper
public interface UserMapper {

    /**
     * 插入用户，自增主键回填到 user.id
     */
    int insert(User user);

    /**
     * 按用户名查询（注册去重校验用）
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 按手机号查询（注册去重校验用）
     */
    User selectByPhone(@Param("phone") String phone);

    /**
     * 按邮箱查询（注册去重校验用）
     */
    User selectByEmail(@Param("email") String email);

    /**
     * 按全局用户 ID 查询（权限校验用）
     */
    User selectByGlobalId(@Param("globalId") String globalId);

    /**
     * 按全局用户 ID 更新用户资料（仅更新非空字段：username / email / phone）
     */
    int updateUser(User user);

    /**
     * 修改密码
     */
    int updatePassword(@Param("globalId") String globalId,
                       @Param("password") String password,
                       @Param("passwordUpdateTime") LocalDateTime passwordUpdateTime);

    /**
     * 锁定账号（防爆破：设置锁定截止时间，并将状态置为锁定）
     */
    int updateLock(@Param("globalId") String globalId, @Param("lockUntil") LocalDateTime lockUntil);

    /**
     * 解除锁定（状态恢复正常，清空锁定截止时间）
     */
    int updateUnlock(@Param("globalId") String globalId);

    /**
     * 登录成功：清锁定、更新最后登录时间与 IP
     */
    int updateLoginSuccess(@Param("globalId") String globalId,
                           @Param("lastLoginTime") LocalDateTime lastLoginTime,
                           @Param("lastLoginIp") String lastLoginIp);
}
