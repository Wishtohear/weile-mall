package com.cyl.manager.ums.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

/**
 * 会员申请对象 ums_member_apply
 *
 * <p>承载「企业会员 / 门店会员 / 成为代理」三类申请及其审核流程。
 *
 * @author weile
 */
@Data
@TableName("ums_member_apply")
public class MemberApply extends BaseAudit {
    /** 申请类型：企业会员 */
    public static final int TYPE_COMPANY = 1;
    /** 申请类型：门店会员 */
    public static final int TYPE_STORE = 2;
    /** 申请类型：成为代理 */
    public static final int TYPE_AGENT = 3;

    /** 审核状态：待审 */
    public static final int AUDIT_PENDING = 0;
    /** 审核状态：通过 */
    public static final int AUDIT_PASS = 1;
    /** 审核状态：拒绝 */
    public static final int AUDIT_REJECT = 2;

    private Long id;

    /** 申请人会员id */
    private Long memberId;

    /** 申请类型：1企业会员 2门店会员 3成为代理 */
    @Excel(name = "申请类型")
    private Integer applyType;

    /** 企业名称（企业会员） */
    @Excel(name = "企业名称")
    private String companyName;

    /** 门店名称（门店会员） */
    @Excel(name = "门店名称")
    private String storeName;

    /** 联系人 */
    @Excel(name = "联系人")
    private String contactName;

    /** 联系电话 */
    @Excel(name = "联系电话")
    private String contactPhone;

    /** 地区（省市区） */
    @Excel(name = "地区")
    private String region;

    /** 详细地址 */
    @Excel(name = "详细地址")
    private String address;

    /** 营业执照图（存 key） */
    private String licensePic;

    /** 申请说明 */
    @Excel(name = "申请说明")
    private String remark;

    /** 审核状态：0待审 1通过 2拒绝 */
    @Excel(name = "审核状态")
    private Integer auditStatus;

    /** 审核备注 */
    @Excel(name = "审核备注")
    private String auditRemark;

    /** 审核人 */
    private Long auditBy;

    /** 审核时间 */
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private java.time.LocalDateTime auditTime;
}
