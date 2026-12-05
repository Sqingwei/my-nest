package live.asquirrelfish.mynest.dto;

import lombok.Data;

/**
 * 前端访问记录请求参数（客户端传来的数据）
 */
@Data
public class FrontendAccessLogDTO {

    /**
     * 客户端传来的 content 字符串（必填）
     * 会存入表字段 request_params（传入参数）
     */
    private String content;

    /** 操作类型（前端传入） */
    private String operationType;

    /** 操作页面（可选，缺省时服务端用请求地址兜底） */
    private String operationPage;

    /** 记录图片地址（可选） */
    private String recordImageUrl;

    /** 操作耗时，毫秒（可选） */
    private Long costTime;

    /** 备注（可选） */
    private String remark;

    /** 创建者（可选） */
    private String creator;
}
