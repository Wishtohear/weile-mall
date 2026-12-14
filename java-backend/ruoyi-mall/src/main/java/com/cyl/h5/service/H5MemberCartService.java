package com.cyl.h5.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.cyl.h5.config.SecurityUtil;
import com.cyl.manager.pms.domain.entity.Sku;
import com.cyl.manager.pms.mapper.SkuMapper;
import com.cyl.manager.ums.domain.entity.MemberCart;
import com.cyl.manager.ums.mapper.MemberCartMapper;
import com.cyl.manager.ums.domain.vo.MemberCartVO;
import com.cyl.manager.ums.domain.form.UpdateMemberCartForm;
import com.ruoyi.common.exception.base.BaseException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 购物车Service业务层处理
 *
 * @author zcc
 */
@Service
public class H5MemberCartService {
    @Autowired
    private MemberCartMapper memberCartMapper;
    @Autowired
    private SkuMapper skuMapper;

    /**
     * 查询购物车
     *
     * @param id 购物车主键
     * @return 购物车
     */
    public MemberCart selectById(Long id) {
        return memberCartMapper.selectOne(memberCartQuery().eq(MemberCart::getId, id));
    }

    /**
     * 查询当前会员的购物车列表
     *
     * @return 当前会员的购物车条目
     */
    public List<MemberCartVO> selectList() {
        List<MemberCart> memberCartList = memberCartMapper.selectList(memberCartQuery());
        if (CollectionUtil.isEmpty(memberCartList)){
            return Collections.emptyList();
        }
        //查sku
        List<Long> skuIdList = memberCartList.stream().map(MemberCart::getSkuId).collect(Collectors.toList());
        QueryWrapper<Sku> skuQw = new QueryWrapper<>();
        skuQw.in("id", skuIdList);
        Map<Long, Sku> skuMap = skuMapper.selectList(skuQw).stream().collect(Collectors.toMap(Sku::getId, it -> it));
        List<MemberCartVO> resList = new ArrayList<>();
        memberCartList.forEach(item -> {
            MemberCartVO memberCartVO = new MemberCartVO();
            BeanUtils.copyProperties(item, memberCartVO);
            if (!skuMap.containsKey(item.getSkuId())){
                memberCartVO.setStatus(0);
                memberCartVO.setSkuIfExist(0);
            }else {
                Sku sku = skuMap.get(item.getSkuId());
                memberCartVO.setPrice(sku.getPrice());
                memberCartVO.setSkuIfExist(1);
            }
            resList.add(memberCartVO);
        });
        return resList;
    }

    /**
     * 新增购物车
     *
     * @param memberCart 购物车
     * @return 结果
     */
    public int insert(MemberCart memberCart) {
        Long memberId = SecurityUtil.getLocalMember().getId();
        memberCart.setMemberId(memberId);
        //判断cart是否存在
        QueryWrapper<MemberCart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("member_id", memberId);
        queryWrapper.eq("sku_id",memberCart.getSkuId());
        queryWrapper.eq("product_id",memberCart.getProductId());
        List<MemberCart> memberCarts = memberCartMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(memberCarts)) {
            memberCart.setId(null);
            memberCart.setStatus(1);
            memberCart.setCreateTime(LocalDateTime.now());
            memberCart.setCreateBy(memberId);
            return memberCartMapper.insert(memberCart);
        }
        MemberCart dbCart = memberCarts.get(0);
        UpdateWrapper<MemberCart> update = new UpdateWrapper<>();
        update.eq("id", dbCart.getId()).eq("member_id", memberId)
                .set("quantity", dbCart.getQuantity() + memberCart.getQuantity())
                .set("update_time", LocalDateTime.now());
        return memberCartMapper.update(null, update);
    }

    /**
     * 修改购物车
     *
     * @param memberCart 购物车
     * @return 结果
     */
    public int update(MemberCart memberCart) {
        Long memberId = SecurityUtil.getLocalMember().getId();
        UpdateWrapper<MemberCart> update = new UpdateWrapper<>();
        update.eq("id", memberCart.getId()).eq("member_id", memberId)
                .set("quantity", memberCart.getQuantity())
                .set("update_time", LocalDateTime.now())
                .set("update_by", memberId);
        return memberCartMapper.update(null, update);
    }
    public int update(UpdateMemberCartForm form) {
        if (form.getNum() == null || form.getId() == null) {
            throw new BaseException("参数错误");
        }
        if (form.getNum() <= 0) {
            return deleteById(form.getId());
        }
        MemberCart cart = new MemberCart();
        cart.setId(form.getId());
        cart.setQuantity(form.getNum());
        return update(cart);
    }

    /**
     * 删除购物车信息
     *
     * @param id 购物车主键
     * @return 结果
     */
    public int deleteById(Long id) {
        return memberCartMapper.delete(memberCartQuery().eq(MemberCart::getId, id));
    }

    /**
     * 删除购物车信息
     *
     * @param ids 购物车主键
     * @return 结果
     */
    public int deleteByIds(String ids) {
        List<Long> idList = Arrays.stream(ids.split(",")).map(it -> Long.parseLong(it)).collect(Collectors.toList());
        if (idList.isEmpty()) {
            return 0;
        }
        return memberCartMapper.delete(memberCartQuery().in(MemberCart::getId, idList));
    }

    public Integer mineCartNum() {
        QueryWrapper<MemberCart> qw = new QueryWrapper<>();
        qw.eq("member_id", SecurityUtil.getLocalMember().getId());
        qw.eq("status", 1);
        qw.select("count(quantity) quantity");
        MemberCart c = memberCartMapper.selectOne(qw);
        if (c == null) {
            return 0;
        }
        return c.getQuantity();
    }

    public List<Long> mineCartIds() {
        List<MemberCart> list = memberCartMapper.selectList(memberCartQuery()
                .eq(MemberCart::getStatus, 1).select(MemberCart::getId));
        return list.stream().map(MemberCart::getId).collect(Collectors.toList());
    }

    /**
     * 构建限定为当前登录会员的购物车查询条件。
     *
     * @return 包含会员归属条件的查询对象
     */
    private LambdaQueryWrapper<MemberCart> memberCartQuery() {
        return new LambdaQueryWrapper<MemberCart>()
                .eq(MemberCart::getMemberId, SecurityUtil.getLocalMember().getId());
    }
}
