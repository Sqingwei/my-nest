package live.asquirrelfish.mynest.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 前端用户访问记录实体，对应表 frontend_access_log
 */
@Data
public class FrontendAccessLog {

    /** 操作ID（UUID，主键） */
    private String id;

    /** 访问IP */
    private String ip;

    /** 操作页面 */
    private String operationPage;

    /** 操作类型 */
    private String operationType;

    /** 传入参数 */
    private String requestParams;

    /** 记录图片地址 */
    private String recordImageUrl;

    /** 浏览器User-Agent原始串 */
    private String userAgent;

    /** 浏览器（Chrome / Edge / Safari ...） */
    private String browser;

    /** 操作系统（Windows / macOS / Android / iOS ...） */
    private String os;

    /** 设备类型（PC / Mobile / Tablet） */
    private String device;

    /** 操作耗时（毫秒） */
    private Long costTime;

    /** 备注 */
    private String remark;

    /** 创建者 */
    private String creator;

    /** 创建时间 */
    private LocalDateTime createTime;
}
