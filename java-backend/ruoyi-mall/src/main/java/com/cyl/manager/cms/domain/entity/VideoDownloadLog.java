package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 视频下载记录对象 cms_video_download_log
 *
 * <p>每次会员成功获取下载地址时写入一条，用于单日下载次数限制与管理端统计。
 * 表只有 create_time，不继承 BaseAudit。
 *
 * @author weile
 */
@Data
@TableName("cms_video_download_log")
public class VideoDownloadLog {
    private Long id;

    /** 视频id，对应 cms_video_case.id */
    private Long videoId;

    /** 视频标题快照 */
    private String videoTitle;

    /** 下载会员id */
    private Long memberId;

    /** 会员昵称快照 */
    private String memberNickname;

    /** 下载时间 */
    private LocalDateTime createTime;
}
