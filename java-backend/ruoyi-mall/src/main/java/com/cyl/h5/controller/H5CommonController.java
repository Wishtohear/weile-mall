package com.cyl.h5.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cyl.h5.config.SecurityUtil;
import com.cyl.manager.ums.domain.entity.Address;
import com.cyl.manager.ums.domain.entity.Feedback;
import com.cyl.manager.ums.domain.entity.Member;
import com.cyl.manager.ums.mapper.AddressMapper;
import com.cyl.manager.ums.domain.dto.AddressDTO;
import com.cyl.manager.ums.service.FeedbackService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.redis.RedisService;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.storage.StorageKeyUtils;
import com.ruoyi.common.storage.StorageProperties;
import com.ruoyi.common.storage.StorageRouter;
import com.ruoyi.common.storage.UploadToken;
import com.ruoyi.common.utils.OssUtils;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RestController
@RequestMapping
public class H5CommonController {

  @Autowired
  private OssUtils ossUtils;
  @Autowired
  private StorageRouter storageRouter;
  @Autowired
  private StorageProperties storageProperties;
  @Autowired
  private RedisTemplate redisTemplate;

  /** 视频上传频率限制（docs/20 §9.3「建议增加登录校验与频率限制」；文档未给数值，暂定单会员 10 次/分钟） */
  private static final int UPLOAD_LIMIT_PER_MINUTE = 10;
  private static final String UPLOAD_LIMIT_KEY = "h5:upload:rate:";
  @Autowired
  private AddressMapper addressMapper;
  @Autowired
  private RedisService redisService;
  @Autowired
  private FeedbackService feedbackService;
  @Autowired
  private ISysConfigService sysConfigService;

  @Log(title = "意见反馈", businessType = BusinessType.INSERT)
  @PostMapping("/h5/feedback/create")
  public ResponseEntity<Integer> add(@RequestBody Feedback feedback) {
    return ResponseEntity.ok(feedbackService.insert(feedback));
  }

  /**
   * 提交预约申请（与意见反馈同表，用 bizType=2 区分）。
   *
   * <p>与 {@code /h5/feedback/create} 的区别：这里强制把 {@code bizType} 定为预约，
   * 避免前端漏传导致数据落到「意见反馈」分类下。
   */
  @Log(title = "预约申请", businessType = BusinessType.INSERT)
  @PostMapping("/h5/appointment/create")
  public AjaxResult createAppointment(@RequestBody Feedback feedback) {
    feedback.setBizType(Feedback.BIZ_APPOINTMENT);
    feedbackService.insert(feedback);
    return AjaxResult.success("预约已提交，我们会尽快与您联系");
  }

  /**
   * 我的预约记录。
   */
  @GetMapping("/h5/appointment/my")
  public AjaxResult myAppointment(@RequestParam(required = false) Integer bizType,
                                  org.springframework.data.domain.Pageable page) {
    Long memberId = com.cyl.h5.config.SecurityUtil.getLocalMember().getId();
    List<Feedback> list = feedbackService.selectMine(memberId, bizType, page);
    long total = list instanceof com.github.pagehelper.Page
        ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size();
    return AjaxResult.success(new org.springframework.data.domain.PageImpl<>(list, page, total));
  }


  @GetMapping("/h5/area")
  public AjaxResult getAddressList() {
    String addresses = redisService.getAddressList();
    if (StringUtils.isNotEmpty(addresses)) {
      List<AddressDTO> addressDTOList = JSON.parseArray(addresses, AddressDTO.class);
      if(addressDTOList.size()>0){
        return AjaxResult.success(addressDTOList);
      }
    }
    QueryWrapper<Address> addressQueryWrapper = new QueryWrapper<>();
    addressQueryWrapper.in("level", Arrays.asList(0,1,2));
    List<Address> addressList = addressMapper.selectList(addressQueryWrapper);
    Map<Long, List<Address>> cityMap = addressList.stream().filter(it -> it.getLevel() == 1).collect(Collectors.groupingBy(it -> it.getParentCode()));
    Map<Long, List<Address>> districtMap = addressList.stream().filter(it -> it.getLevel() == 2).collect(Collectors.groupingBy(it -> it.getParentCode()));
    List<AddressDTO> result = new ArrayList<>();
    addressList.stream().filter(it -> it.getLevel() == 0).forEach(it -> {
      AddressDTO dto = new AddressDTO();
      dto.setId(it.getCode());
      dto.setLevel("province");
      dto.setName(it.getName());
      dto.setPid(0L);
      //获取城市列表
      List<AddressDTO> child = new ArrayList<>();
      if (cityMap.containsKey(it.getCode())) {
        cityMap.get(it.getCode()).forEach(city -> {
          AddressDTO cityDto = new AddressDTO();
          cityDto.setId(city.getCode());
          cityDto.setLevel("city");
          cityDto.setName(city.getName());
          cityDto.setPid(city.getParentCode());
          cityDto.setChildren(districtMap.containsKey(city.getCode()) ?
            districtMap.get(city.getCode()).stream().map(district -> {
              AddressDTO districtDto = new AddressDTO();
              districtDto.setId(district.getCode());
              districtDto.setLevel("district");
              districtDto.setName(district.getName());
              districtDto.setPid(district.getParentCode());
              return districtDto;
            }).collect(Collectors.toList()) : Collections.EMPTY_LIST);
          child.add(cityDto);
        });
      }
      dto.setChildren(child);
      result.add(dto);
    });
    redisService.setAddressList(JSON.toJSONString(result));
    return AjaxResult.success(result);
  }

  /**
   * 小程序/H5 图片上传。
   * <p>内部改为 StorageRouter，返回结构保持 {@code AjaxResult.successData(url)} 不变，
   * 前端零改动（详见 docs/10 S1-4）。
   */
  @PostMapping("/h5/file/upload")
  public AjaxResult uploadFile(MultipartFile file) {
    String key = storageRouter.upload(file, "image", file.getContentType());
    return AjaxResult.successData(storageRouter.getUrl(key));
  }

  /**
   * 视频上传（大文件）。
   * <p>走七牛云（storage.router 按 biz=video 路由），返回 key 供入库。
   * <p>鉴权：要求已登录会员（docs/20 §6.3 安全加固），未登录返回 401。
   */
  @PostMapping("/h5/file/uploadVideo")
  public AjaxResult uploadVideo(MultipartFile file) {
    AjaxResult limitResult = checkUploadRateLimit();
    if (limitResult != null) {
      return limitResult;
    }
    Member member = SecurityUtil.getLocalMember();
    if (member == null) {
      return AjaxResult.error(HttpStatus.UNAUTHORIZED, "请先登录后再上传视频");
    }
    String ext = StorageKeyUtils.extOf(file.getOriginalFilename());
    if (!StorageKeyUtils.extAllowed(ext, storageProperties.getAllowedVideoExt())) {
      return AjaxResult.error("不支持的视频格式：" + ext + "，仅支持 "
          + storageProperties.getAllowedVideoExt());
    }
    long maxBytes = (long) storageProperties.getMaxVideoSizeMb() * 1024 * 1024;
    if (file.getSize() > maxBytes) {
      return AjaxResult.error("视频超过大小限制：" + storageProperties.getMaxVideoSizeMb() + "MB");
    }
    String key = storageRouter.upload(file, "video", file.getContentType());
    Map<String, Object> data = new HashMap<>();
    data.put("key", key);
    data.put("url", storageRouter.getUrl(key));
    data.put("size", file.getSize());
    return AjaxResult.success(data);
  }

  /**
   * 生成前端直传凭证（视频推荐走后端中转，本接口供后续大文件直传使用）。
   * <p>鉴权：要求已登录会员（docs/20 §6.3 安全加固），未登录返回 401。
   */
  @GetMapping("/h5/file/uploadToken")
  public AjaxResult uploadToken(@RequestParam(required = false) String biz,
                                @RequestParam(required = false) String ext) {
    AjaxResult limitResult = checkUploadRateLimit();
    if (limitResult != null) {
      return limitResult;
    }
    Member member = SecurityUtil.getLocalMember();
    if (member == null) {
      return AjaxResult.error(HttpStatus.UNAUTHORIZED, "请先登录后再获取上传凭证");
    }
    String bizName = StringUtils.isBlank(biz) ? "video" : biz;
    String key = StorageKeyUtils.buildKey(bizName, StringUtils.isBlank(ext) ? "mp4" : ext);
    UploadToken token = storageRouter.getUploadToken(key, 3600);
    return AjaxResult.success(token);
  }

  /**
   * 上传接口的登录态兜底 + 频率限制（按会员维度，60 秒窗口）。
   *
   * @return null 表示通过；非 null 为应直接返回的错误结果
   */
  private AjaxResult checkUploadRateLimit() {
    Member member = SecurityUtil.getLocalMember();
    if (member == null) {
      return AjaxResult.error(HttpStatus.UNAUTHORIZED, "请先登录后再上传");
    }
    String key = UPLOAD_LIMIT_KEY + member.getId();
    Long count = redisTemplate.opsForValue().increment(key, 1);
    if (count != null && count == 1L) {
      redisTemplate.expire(key, 60, TimeUnit.SECONDS);
    }
    if (count != null && count > UPLOAD_LIMIT_PER_MINUTE) {
      return AjaxResult.error("上传过于频繁，请稍后再试（每分钟最多 " + UPLOAD_LIMIT_PER_MINUTE + " 次）");
    }
    return null;
  }

  @GetMapping("/no-auth/config/get")
  public AjaxResult getSysConfig(String configKey) {
    String s = sysConfigService.selectConfigByKey(configKey);
    return AjaxResult.successData(s);
  }

}
