package com.cyl.manager.ums.domain.query;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 意见反馈 / 预约申请 查询对象
 *
 * @author zcc
 */
@Data
public class FeedbackQuery {
    /** 业务类型：1意见反馈 2预约申请 3企业会员申请 4门店会员申请 5成为代理 精确匹配 */
    private Integer bizType;

    /** 类型（自由文本） 精确匹配 */
    private String type;

    /** 具体说明 精确匹配 */
    private String content;

    /** 图片 精确匹配 */
    private String images;

    /** 联系电话 精确匹配 */
    private String phone;

    /** 联系人 模糊匹配 */
    private String contactNameLike;

    /** 处理状态 0待处理 1已联系 2已完成 3已关闭 */
    private Integer handleStatus;

    /** 处理时间 精确匹配 */
    private LocalDateTime handleTime;

    private String beginTime;

    private String endTime;

}
