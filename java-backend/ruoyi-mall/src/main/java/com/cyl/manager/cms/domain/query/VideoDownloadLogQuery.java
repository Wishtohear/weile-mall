package com.cyl.manager.cms.domain.query;

import lombok.Data;

/**
 * 视频下载记录管理端查询条件
 *
 * @author weile
 */
@Data
public class VideoDownloadLogQuery {
    /** 视频id */
    private Long videoId;
    /** 下载会员id */
    private Long memberId;
    /** 视频标题关键字 */
    private String keyword;
}
