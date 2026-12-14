package com.cyl.manager.ums.domain.form;

import lombok.Data;

@Data
public class ChangeMemberStatusForm {
    private Long memberId;
    private Integer status;
    /** 会员等级（修改等级接口使用） */
    private Integer level;
}
