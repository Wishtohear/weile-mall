package com.cyl.h5.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.cyl.h5.config.SecurityUtil;
import com.cyl.manager.ums.domain.entity.MemberAddress;
import com.cyl.manager.ums.mapper.MemberAddressMapper;
import com.cyl.manager.ums.domain.form.MemberAddressForm;
import com.cyl.manager.ums.domain.vo.MemberAddressVO;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.AesCryptoUtils;
import com.ruoyi.common.utils.PhoneUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 会员收货地址Service业务层处理
 * 
 * @author sjm
 */
@Service
@Transactional
public class H5MemberAddressService {
    @Autowired
    private MemberAddressMapper memberAddressMapper;

    @Value("${aes.key}")
    private String aesKey;

    /**
     * 查询会员收货地址
     * 
     * @param id 会员收货地址主键
     * @return 会员收货地址
     */
   
    public MemberAddressVO selectById(Long id) {
        MemberAddress memberAddress = memberAddressMapper.selectOne(
                memberAddressQuery(SecurityUtil.getLocalMember().getId()).eq("id", id));
        if (memberAddress == null) {
            throw new ServiceException("未查询到收货地址");
        }
        MemberAddressVO memberAddressVO = new MemberAddressVO();
        BeanUtils.copyProperties(memberAddress, memberAddressVO);
        memberAddressVO.setPhone(AesCryptoUtils.decrypt(aesKey, memberAddress.getPhoneEncrypted()));
        return memberAddressVO;
    }

    public List<MemberAddressVO> selectList() {
        List<MemberAddress> memberAddressesList = memberAddressMapper.selectList(
                memberAddressQuery(SecurityUtil.getLocalMember().getId()));
        return  memberAddressesList.stream().map(it -> {
            MemberAddressVO vo = new MemberAddressVO();
            BeanUtils.copyProperties(it, vo);
            vo.setPhone(AesCryptoUtils.decrypt(aesKey, it.getPhoneEncrypted()));
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 新增会员收货地址
     * 
     * @param memberAddressForm 会员收货地址
     * @return 结果
     */
    public int insert(MemberAddressForm memberAddressForm) {
        Long memberId = SecurityUtil.getLocalMember().getId();
        if (Integer.valueOf(1).equals(memberAddressForm.getIsDefault())) {
            //将别的设置为0
            memberAddressMapper.updateDefault(0, memberId);
        }
        MemberAddress memberAddress = new MemberAddress();
        BeanUtils.copyProperties(memberAddressForm, memberAddress);
        memberAddress.setId(null);
        memberAddress.setPhoneHidden(PhoneUtils.hidePhone(memberAddressForm.getPhone()));
        memberAddress.setPhoneEncrypted(AesCryptoUtils.encrypt(aesKey, memberAddressForm.getPhone()));
        memberAddress.setMemberId(memberId);
        memberAddress.setCreateTime(LocalDateTime.now());
        return memberAddressMapper.insert(memberAddress);
    }

    /**
     * 修改会员收货地址
     * 
     * @param memberAddressForm 会员收货地址
     * @return 结果
     */
   
    public int update(MemberAddressForm memberAddressForm) {
        Long memberId = SecurityUtil.getLocalMember().getId();
        Long addressId = memberAddressForm.getId();
        QueryWrapper<MemberAddress> query = memberAddressQuery(memberId).eq("id", addressId);
        MemberAddress memberAddress = memberAddressMapper.selectOne(query);
        if (memberAddress == null) {
            return 0;
        }
        if (!Objects.equals(memberAddress.getProvince(), memberAddressForm.getProvince())
                || !Objects.equals(memberAddress.getCity(), memberAddressForm.getCity())
                || !Objects.equals(memberAddress.getDistrict(), memberAddressForm.getDistrict())) {
            // 行政区划变更时清除原区划编号，避免名称和编号指向不同地址
            memberAddress.setProvinceId(null);
            memberAddress.setCityId(null);
            memberAddress.setDistrictId(null);
        }
        BeanUtils.copyProperties(memberAddressForm, memberAddress, "id", "memberId");
        memberAddress.setPhoneHidden(PhoneUtils.hidePhone(memberAddressForm.getPhone()));
        memberAddress.setPhoneEncrypted(AesCryptoUtils.encrypt(aesKey, memberAddressForm.getPhone()));
        memberAddress.setUpdateTime(LocalDateTime.now());
        memberAddress.setUpdateBy(memberId);
        int rows = memberAddressMapper.update(memberAddress, query);
        if (rows == 1 && Integer.valueOf(1).equals(memberAddressForm.getIsDefault())) {
            // 设为默认地址后，清除当前会员其他地址的默认标记
            UpdateWrapper<MemberAddress> update = new UpdateWrapper<>();
            update.eq("member_id", memberId).ne("id", addressId).eq("is_default", 1).set("is_default", 0);
            memberAddressMapper.update(null, update);
        }
        return rows;
    }

    /**
     * 批量删除会员收货地址
     * 
     * @param ids 需要删除的会员收货地址主键
     * @return 结果
     */
   
    public int deleteByIds(Long[] ids) {
        if (ids.length == 0) {
            return 0;
        }
        return memberAddressMapper.delete(memberAddressQuery(SecurityUtil.getLocalMember().getId())
                .in("id", Arrays.asList(ids)));
    }

    /**
     * 删除会员收货地址信息
     * 
     * @param id 会员收货地址主键
     * @return 结果
     */
   
    public int deleteById(Long id) {
        return memberAddressMapper.delete(memberAddressQuery(SecurityUtil.getLocalMember().getId()).eq("id", id));
    }

    public MemberAddressVO getDefault() {
        QueryWrapper<MemberAddress> queryWrapper = memberAddressQuery(SecurityUtil.getLocalMember().getId())
                .eq("is_default", 1);
        List<MemberAddress> list = memberAddressMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(list)){
            return null;
        }
        MemberAddressVO memberAddressVO = new MemberAddressVO();
        BeanUtils.copyProperties(list.get(0), memberAddressVO);
        memberAddressVO.setPhone(AesCryptoUtils.decrypt(aesKey, list.get(0).getPhoneEncrypted()));
        return memberAddressVO;
    }

    /**
     * 构建限于指定会员的收货地址查询条件。
     *
     * @param memberId 登录会员编号
     * @return 包含会员归属条件的查询对象
     */
    private QueryWrapper<MemberAddress> memberAddressQuery(Long memberId) {
        return new QueryWrapper<MemberAddress>().eq("member_id", memberId);
    }
}
