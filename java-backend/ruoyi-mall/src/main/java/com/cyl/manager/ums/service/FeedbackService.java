package com.cyl.manager.ums.service;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.cyl.h5.config.SecurityUtil;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import com.cyl.manager.ums.mapper.FeedbackMapper;
import com.cyl.manager.ums.domain.entity.Feedback;
import com.cyl.manager.ums.domain.query.FeedbackQuery;

/**
 * 意见反馈Service业务层处理
 *
 *
 * @author zcc
 */
@Service
public class FeedbackService {
    @Autowired
    private FeedbackMapper feedbackMapper;

    /**
     * 查询意见反馈
     *
     * @param id 意见反馈主键
     * @return 意见反馈
     */
    public Feedback selectById(Long id) {
        return feedbackMapper.selectById(id);
    }

    /**
     * 查询意见反馈列表
     *
     * @param query 查询条件
     * @param page 分页条件
     * @return 意见反馈
     */
    public List<Feedback> selectList(FeedbackQuery query, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<Feedback> qw = new QueryWrapper<>();
        Integer bizType = query.getBizType();
        if (bizType != null) {
            qw.eq("biz_type", bizType);
        }
        String type = query.getType();
        if (!StringUtils.isEmpty(type)) {
            qw.eq("type", type);
        }
        String content = query.getContent();
        if (!StringUtils.isEmpty(content)) {
            qw.eq("content", content);
        }
        String images = query.getImages();
        if (!StringUtils.isEmpty(images)) {
            qw.eq("images", images);
        }
        String phone = query.getPhone();
        if (!StringUtils.isEmpty(phone)) {
            qw.eq("phone", phone);
        }
        String contactNameLike = query.getContactNameLike();
        if (!StringUtils.isEmpty(contactNameLike)) {
            qw.like("contact_name", contactNameLike.trim());
        }
        Integer handleStatus = query.getHandleStatus();
        if (handleStatus != null) {
            qw.eq("handle_status", handleStatus);
        }
        LocalDateTime handleTime = query.getHandleTime();
        if (handleTime != null) {
            qw.eq("handle_time", handleTime);
        }
        if (!StringUtils.isEmpty(query.getBeginTime()) && !StringUtils.isEmpty(query.getEndTime())){
            qw.ge("create_time", query.getBeginTime());
            qw.lt("create_time", query.getEndTime());
        }
        qw.orderByDesc("id");
        return feedbackMapper.selectList(qw);
    }

    /**
     * 新增意见反馈 / 预约申请。
     *
     * <p>{@code bizType} 缺省为意见反馈（1），保证老接口 {@code /h5/feedback/create}
     * 在不传 bizType 时行为与改造前完全一致。
     */
    public int insert(Feedback feedback) {
        feedback.setCreateTime(LocalDateTime.now());
        feedback.setCreateBy(SecurityUtil.getLocalMember().getId());
        feedback.setHandleStatus(0);
        if (feedback.getBizType() == null) {
            feedback.setBizType(Feedback.BIZ_FEEDBACK);
        }
        return feedbackMapper.insert(feedback);
    }

    /**
     * 修改意见反馈
     *
     * @param feedback 意见反馈
     * @return 结果
     */
    public int update(Feedback feedback) {
        return feedbackMapper.updateById(feedback);
    }

    /**
     * 删除意见反馈信息
     *
     * @param id 意见反馈主键
     * @return 结果
     */
    public int deleteById(Long id) {
        return feedbackMapper.deleteById(id);
    }

    public Integer updateMark(Feedback feedback) {
        UpdateWrapper<Feedback> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("remark",feedback.getRemark())
                .eq("id",feedback.getId());
        return feedbackMapper.update(null,updateWrapper);
    }

    public Integer changeStatus(Feedback dto) {
        UpdateWrapper<Feedback> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", dto.getId());
        wrapper.set("handle_status", dto.getHandleStatus())
                .set("handle_time", LocalDateTime.now());
        // 记录处理人与处理备注，便于追溯（前端可能不传，此时保持原值）
        Long userId = null;
        try {
            userId = com.ruoyi.common.utils.SecurityUtils.getUserId();
        } catch (Exception ignored) {
            // 非管理端登录态（理论上不会走到这里），忽略即可，不记录处理人
        }
        if (userId != null) {
            wrapper.set("handle_by", userId);
        }
        if (StringUtils.isNotEmpty(dto.getHandleRemark())) {
            wrapper.set("handle_remark", dto.getHandleRemark());
        }
        return feedbackMapper.update(null, wrapper);
    }

    /**
     * 查询当前登录会员的预约/申请记录（小程序「我的-预约记录」用）。
     *
     * @param memberId 会员id
     * @param bizType  业务类型，null 表示全部
     * @param page     分页
     */
    public List<Feedback> selectMine(Long memberId, Integer bizType, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<Feedback> qw = new QueryWrapper<>();
        qw.eq("create_by", memberId);
        if (bizType != null) {
            qw.eq("biz_type", bizType);
        }
        qw.orderByDesc("id");
        return feedbackMapper.selectList(qw);
    }
}
