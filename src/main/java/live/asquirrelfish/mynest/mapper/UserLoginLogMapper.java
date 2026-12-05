package live.asquirrelfish.mynest.mapper;

import live.asquirrelfish.mynest.entity.UserLoginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户登录日志 Mapper
 */
@Mapper
public interface UserLoginLogMapper {

    /**
     * 插入一条登录日志
     */
    int insert(UserLoginLog log);
}
