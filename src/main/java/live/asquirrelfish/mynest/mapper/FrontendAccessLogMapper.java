package live.asquirrelfish.mynest.mapper;

import live.asquirrelfish.mynest.entity.FrontendAccessLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 前端用户访问记录 Mapper
 */
@Mapper
public interface FrontendAccessLogMapper {

    /**
     * 插入一条访问记录
     */
    int insert(FrontendAccessLog log);
}
