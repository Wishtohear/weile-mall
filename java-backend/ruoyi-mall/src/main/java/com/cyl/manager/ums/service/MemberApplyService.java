package com.cyl.manager.ums.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cyl.manager.ums.domain.entity.Member;
import com.cyl.manager.ums.domain.entity.MemberApply;
import com.cyl.manager.ums.mapper.MemberApplyMapper;
import com.cyl.manager.ums.mapper.MemberMapper;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.exception.base.BaseException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会员申请Service业务层处理
 *
 * @author weile
 */
@Service
public class MemberApplyService {

    @Autowired
    private MemberApplyMapper memberApplyMapper;

    @Autowired
    private MemberMapper memberMapper;

    public MemberApply selectById(Long id) {
        return memberApplyMapper.selectById(id);
    }

    /**
     * 管理端列表：按类型/状态筛选。
     */
    public List<MemberApply> selectList(Integer applyType, Integer auditStatus, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<MemberApply> qw = new QueryWrapper<>();
        if (applyType != null) {
            qw.eq("apply_type", applyType);
        }
        if (auditStatus != null) {
            qw.eq("audit_status", auditStatus);
        }
        qw.orderByDesc("id");
        return memberApplyMapper.selectList(qw);
    }

    /**
     * 提交申请。
     *
     * <p>同一会员同类型若已有「待审」记录，拒绝重复提交，避免后台堆积重复数据。
     */
    public int submit(MemberApply apply) {
        if (apply.getMemberId() == null) {
            throw new BaseException("申请人不能为空");
        }
        if (apply.getApplyType() == null) {
            throw new BaseException("申请类型不能为空");
        }
        QueryWrapper<MemberApply> qw = new QueryWrapper<>();
        qw.eq("member_id", apply.getMemberId());
        qw.eq("apply_type", apply.getApplyType());
        qw.eq("audit_status", MemberApply.AUDIT_PENDING);
        if (memberApplyMapper.selectCount(qw) > 0) {
            throw new BaseException("您已提交过同类申请，请等待审核结果");
        }
        apply.setAuditStatus(MemberApply.AUDIT_PENDING);
        apply.setCreateTime(LocalDateTime.now());
        apply.setCreateBy(apply.getMemberId());
        return memberApplyMapper.insert(apply);
    }

    /**
     * 审核：通过 / 拒绝。
     *
     * <p>「企业会员 / 门店会员」审核通过时自动把 {@code ums_member.level} 升为 1（已是会员不降级）；
     * 「成为代理」走分销商流程，不改会员等级。
     */
    @Transactional(rollbackFor = Exception.class)
    public int audit(Long id, Integer auditStatus, String auditRemark, Long auditBy) {
        if (auditStatus == null
                || (auditStatus != MemberApply.AUDIT_PASS && auditStatus != MemberApply.AUDIT_REJECT)) {
            throw new BaseException("审核状态只能是 1通过 或 2拒绝");
        }
        MemberApply db = memberApplyMapper.selectById(id);
        if (db == null) {
            throw new BaseException("申请记录不存在");
        }
        if (db.getAuditStatus() != null && db.getAuditStatus() != MemberApply.AUDIT_PENDING) {
            throw new BaseException("该申请已审核，不能重复审核");
        }
        // 全局 update-strategy: ignored → 用 UpdateWrapper 只 set 变更列
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<MemberApply> uw =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        uw.eq("id", id);
        uw.set("audit_status", auditStatus);
        uw.set("audit_by", auditBy);
        uw.set("audit_time", LocalDateTime.now());
        uw.set("update_by", auditBy);
        uw.set("update_time", LocalDateTime.now());
        if (StringUtils.isNotEmpty(auditRemark)) {
            uw.set("audit_remark", auditRemark);
        }
        int updated = memberApplyMapper.update(null, uw);
        if (auditStatus == MemberApply.AUDIT_PASS
                && db.getApplyType() != null
                && (db.getApplyType() == MemberApply.TYPE_COMPANY || db.getApplyType() == MemberApply.TYPE_STORE)) {
            upgradeMemberLevel(db.getMemberId());
        }
        return updated;
    }

    /**
     * 会员等级升级为 1（仅当当前 level 为 NULL 或 0 时更新，不覆盖更高等级）。
     */
    private void upgradeMemberLevel(Long memberId) {
        if (memberId == null) {
            return;
        }
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            return;
        }
        if (member.getLevel() != null && member.getLevel() > 0) {
            return;
        }
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Member> mw =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        mw.eq("id", memberId);
        mw.set("level", 1);
        mw.set("update_time", LocalDateTime.now());
        memberMapper.update(null, mw);
    }

    /**
     * 当前会员的申请记录。
     */
    public List<MemberApply> selectMine(Long memberId, Integer applyType, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<MemberApply> qw = new QueryWrapper<>();
        qw.eq("member_id", memberId);
        if (applyType != null) {
            qw.eq("apply_type", applyType);
        }
        qw.orderByDesc("id");
        return memberApplyMapper.selectList(qw);
    }

    public int updateRemark(Long id, String remark) {
        if (StringUtils.isEmpty(remark)) {
            throw new BaseException("备注不能为空");
        }
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<MemberApply> uw =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        uw.eq("id", id);
        uw.set("remark", remark);
        uw.set("update_time", LocalDateTime.now());
        return memberApplyMapper.update(null, uw);
    }
}
