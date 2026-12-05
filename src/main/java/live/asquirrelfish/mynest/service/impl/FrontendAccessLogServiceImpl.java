package live.asquirrelfish.mynest.service.impl;

import live.asquirrelfish.mynest.dto.FrontendAccessLogDTO;
import live.asquirrelfish.mynest.entity.FrontendAccessLog;
import live.asquirrelfish.mynest.mapper.FrontendAccessLogMapper;
import live.asquirrelfish.mynest.service.FrontendAccessLogService;
import live.asquirrelfish.mynest.util.UserAgentUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 前端用户访问记录 Service 实现
 */
@Service
public class FrontendAccessLogServiceImpl implements FrontendAccessLogService {

    private final FrontendAccessLogMapper frontendAccessLogMapper;

    public FrontendAccessLogServiceImpl(FrontendAccessLogMapper frontendAccessLogMapper) {
        this.frontendAccessLogMapper = frontendAccessLogMapper;
    }

    @Override
    public String record(FrontendAccessLogDTO dto, String ip, String userAgent) {
        FrontendAccessLog log = new FrontendAccessLog();

        // 主键：UUID
        log.setId(UUID.randomUUID().toString());

        // 服务端从请求中获取的元素
        log.setIp(ip);
        log.setUserAgent(userAgent);
        log.setOperationType(dto.getOperationType());

        // 根据 User-Agent 推导浏览器、操作系统、设备类型
        log.setBrowser(UserAgentUtil.parseBrowser(userAgent));
        log.setOs(UserAgentUtil.parseOs(userAgent));
        log.setDevice(UserAgentUtil.parseDevice(userAgent));

        // 客户端传来的元素
        log.setRequestParams(dto.getContent());
        log.setOperationPage(dto.getOperationPage());
        log.setRecordImageUrl(dto.getRecordImageUrl());
        log.setCostTime(dto.getCostTime());
        log.setRemark(dto.getRemark());
        log.setCreator(dto.getCreator());

        // 创建时间
        log.setCreateTime(LocalDateTime.now());

        frontendAccessLogMapper.insert(log);
        return log.getId();
    }
}
