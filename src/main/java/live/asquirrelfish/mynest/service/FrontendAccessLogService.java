package live.asquirrelfish.mynest.service;

import live.asquirrelfish.mynest.dto.FrontendAccessLogDTO;

/**
 * 前端用户访问记录 Service
 */
public interface FrontendAccessLogService {

    /**
     * 组装 bean 并插入一条访问记录
     *
     * @param dto       客户端传来的数据（content 等）
     * @param ip        由服务端解析出的访问 IP
     * @param userAgent 请求头 User-Agent
     * @return 生成的记录 id（UUID）
     */
    String record(FrontendAccessLogDTO dto, String ip, String userAgent);
}
