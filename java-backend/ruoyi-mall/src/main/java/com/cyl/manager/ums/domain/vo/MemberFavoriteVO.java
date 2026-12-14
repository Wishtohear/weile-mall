package com.cyl.manager.ums.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员收藏视图对象（收藏列表页用）。
 *
 * <p>收藏表只存 {@code bizType + bizId}，这里把关联业务的标题/主图/价格补全，
 * 避免小程序拿到 id 后再逐个请求详情。
 *
 * @author weile
 */
@Data
public class MemberFavoriteVO {
    private Long id;
    /** 1商品 2视频案例 3产品介绍 */
    private Integer bizType;
    private Long bizId;
    private String title;
    private String pic;
    private BigDecimal price;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
