package com.cyl.manager.ums.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.cyl.manager.oms.mapper.AftersaleMapper;
import com.cyl.manager.oms.mapper.OrderMapper;
import com.cyl.manager.ums.domain.entity.Member;
import com.cyl.manager.ums.domain.entity.MemberCart;
import com.cyl.manager.ums.mapper.MemberCartMapper;
import com.cyl.manager.ums.mapper.MemberMapper;
import com.cyl.manager.ums.domain.form.ChangeMemberStatusForm;
import com.cyl.manager.ums.domain.query.MemberQuery;
import com.cyl.manager.ums.domain.vo.MemberDataStatisticsVO;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.utils.AesCryptoUtils;
import com.ruoyi.common.utils.SortUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 会员信息Service业务层处理
 *
 *
 * @author zcc
 */
@Service
public class MemberService {
    @Autowired
    private MemberMapper memberMapper;
    @Value("${aes.key}")
    private String aesKey;

    @Autowired
    private MemberCartMapper memberCartMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private AftersaleMapper aftersaleMapper;
    @Autowired
    private com.cyl.manager.ums.mapper.MemberAccountMapper memberAccountMapper;
    @Autowired
    private com.cyl.manager.mkt.mapper.DistributorMapper distributorMapper;

    /**
     * 查询会员信息
     *
     * @param id 会员信息主键
     * @return 会员信息
     */
    public Member selectById(Long id) {
        return memberMapper.selectById(id);
    }

    /**
     * 查询会员信息列表
     *
     * @param query 查询条件
     * @param page 分页条件
     * @return 会员信息
     */
    public List<Member> selectList(MemberQuery query, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize(), SortUtil.sort2string(page.getSort(),"id desc"));
        }
        QueryWrapper<Member> qw = new QueryWrapper<>();
        String nicknameLike = query.getNickname();
        if (!StringUtils.isEmpty(nicknameLike)) {
            qw.like("nickname", nicknameLike);
        }
        String phone = query.getPhone();
        if (!StringUtils.isEmpty(phone)) {
            qw.eq("phone_encrypted", AesCryptoUtils.encrypt(aesKey, phone));
        }
        if (!StringUtils.isEmpty(query.getBeginTime()) && !StringUtils.isEmpty(query.getEndTime())){
            qw.ge("create_time", query.getBeginTime());
            qw.lt("create_time", query.getEndTime());
        }
        if (query.getHasMark() != null) {
            switch (query.getHasMark()) {
                case 0:
                    qw.isNull("mark").or().eq("mark","");
                    break;
                case 1:
                    qw.isNotNull("mark").ne("mark","");
                    break;
                default:
                    break;
            }
        }
        if (query.getStatus() != null){
            qw.eq("status", query.getStatus());
        }
        List<Member> list = memberMapper.selectList(qw);
        fillAccountFields(list);
        return list;
    }

    /**
     * 列表补充钱包余额与累计佣金（管理端会员列表展示用，避免显示写死的 0.00）。
     */
    private void fillAccountFields(List<Member> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> ids = list.stream().map(Member::getId).filter(it -> it != null)
                .collect(java.util.stream.Collectors.toList());
        if (ids.isEmpty()) {
            return;
        }
        java.util.Map<Long, BigDecimal> moneyMap = new java.util.HashMap<>();
        for (com.cyl.manager.ums.domain.entity.MemberAccount acc
                : memberAccountMapper.selectBatchIds(ids)) {
            if (acc != null && acc.getMemberId() != null) {
                moneyMap.put(acc.getMemberId(), acc.getMoneyBalance() == null
                        ? BigDecimal.ZERO : acc.getMoneyBalance());
            }
        }
        java.util.Map<Long, BigDecimal> commissionMap = new java.util.HashMap<>();
        QueryWrapper<com.cyl.manager.mkt.domain.entity.Distributor> dq = new QueryWrapper<>();
        dq.in("member_id", ids);
        for (com.cyl.manager.mkt.domain.entity.Distributor d : distributorMapper.selectList(dq)) {
            if (d != null && d.getMemberId() != null) {
                commissionMap.put(d.getMemberId(), d.getTotalCommission() == null
                        ? BigDecimal.ZERO : d.getTotalCommission());
            }
        }
        for (Member m : list) {
            m.setMoneyBalance(moneyMap.getOrDefault(m.getId(), BigDecimal.ZERO));
            m.setTotalCommission(commissionMap.getOrDefault(m.getId(), BigDecimal.ZERO));
        }
    }

    /**
     * 新增会员信息
     *
     * @param member 会员信息
     * @return 结果
     */
    public int insert(Member member) {
        member.setCreateTime(LocalDateTime.now());
        return memberMapper.insert(member);
    }

    /**
     * 修改会员信息
     *
     * @param member 会员信息
     * @return 结果
     */
    public int update(Member member) {
        return memberMapper.updateById(member);
    }

    public int updateMark(Member member) {
        UpdateWrapper<Member> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("mark",member.getMark())
                .set("update_time",LocalDateTime.now())
                .eq("id",member.getId());
        return memberMapper.update(null,updateWrapper);
    }

    /**
     * 删除会员信息信息
     *
     * @param id 会员信息主键
     * @return 结果
     */
    public int deleteById(Long id) {
        return memberMapper.deleteById(id);
    }

    public Integer changeStatus(ChangeMemberStatusForm dto) {
        UpdateWrapper<Member> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", dto.getMemberId());
        wrapper.set("status", dto.getStatus());
        return memberMapper.update(null, wrapper);
    }

    /**
     * 修改会员等级（管理端：0普通 1会员；用于视频下载等会员权益判定）。
     */
    public Integer changeLevel(Long memberId, Integer level) {
        if (memberId == null) {
            throw new IllegalArgumentException("会员ID不能为空");
        }
        if (level == null || level < 0) {
            throw new IllegalArgumentException("会员等级必须为不小于 0 的整数");
        }
        Member db = memberMapper.selectById(memberId);
        if (db == null) {
            throw new IllegalArgumentException("会员不存在");
        }
        UpdateWrapper<Member> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", memberId);
        wrapper.set("level", level);
        wrapper.set("update_time", LocalDateTime.now());
        return memberMapper.update(null, wrapper);
    }

    public String getPhoneDecrypted(String phoneEncrypted) {
        return AesCryptoUtils.decrypt(aesKey, phoneEncrypted);
    }

    public MemberDataStatisticsVO viewStatistics(Long memberId) {
        LambdaQueryWrapper<MemberCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberCart::getMemberId, memberId);
        int cartCount = memberCartMapper.selectCount(wrapper);
        MemberDataStatisticsVO vo = orderMapper.statOrderCountAndAmount(memberId);
        vo.setCartCount(cartCount);
        vo.setAftersaleCount(aftersaleMapper.countByMemberId(memberId));
        return vo;
    }
}
