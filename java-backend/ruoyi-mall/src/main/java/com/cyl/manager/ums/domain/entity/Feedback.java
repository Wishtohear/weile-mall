package com.cyl.manager.ums.domain.entity;

import java.time.LocalDateTime;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableName;
/**
 * 意见反馈对象 ums_feedback
 *
 * <p>本表同时承载「意见反馈（1）/ 预约申请（2）/ 企业会员申请（3）/
 * 门店会员申请（4）/ 成为代理（5）」，用 {@code bizType} 区分。
 * 原有 {@code type}（varchar）是自由文本，语义不同，不要混用。
 *
 * @author zcc
 */
@Data
@TableName("ums_feedback")
public class Feedback {
    private static final long serialVersionUID = 1L;

    /** 业务类型：意见反馈 */
    public static final int BIZ_FEEDBACK = 1;
    /** 业务类型：预约申请 */
    public static final int BIZ_APPOINTMENT = 2;
    /** 业务类型：企业会员申请 */
    public static final int BIZ_COMPANY_APPLY = 3;
    /** 业务类型：门店会员申请 */
    public static final int BIZ_STORE_APPLY = 4;
    /** 业务类型：成为代理 */
    public static final int BIZ_AGENT_APPLY = 5;

    private Long id;

    /** 业务类型：1意见反馈 2预约申请 3企业会员申请 4门店会员申请 5成为代理 */
    @Excel(name = "业务类型")
    private Integer bizType;

    /** 类型（自由文本，历史字段） */
    @Excel(name = "类型")
    private String type;

    /** 具体说明 */
    @Excel(name = "具体说明")
    private String content;

    /** 图片 */
    @Excel(name = "图片")
    private String images;

    /** 联系电话 */
    @Excel(name = "联系电话")
    private String phone;

    /** 联系人姓名 */
    @Excel(name = "联系人")
    private String contactName;

    /** 地区（省市区） */
    @Excel(name = "地区")
    private String region;

    /** 详细地址 */
    @Excel(name = "详细地址")
    private String address;

    /** 创建人（会员id） */
    private Long createBy;

    /** 创建时间 */
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 处理状态 0待处理 1已联系 2已完成 3已关闭 */
    @Excel(name = "处理状态")
    private Integer handleStatus;

    /** 处理人（后台用户id） */
    @Excel(name = "处理人")
    private Long handleBy;

    /** 处理备注 */
    @Excel(name = "处理备注")
    private String handleRemark;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 处理时间 */
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "处理时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handleTime;

    /** 预约上门时间 */
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "预约时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime appointTime;

    /** 门店id（门店会员申请用） */
    private Long storeId;

}
