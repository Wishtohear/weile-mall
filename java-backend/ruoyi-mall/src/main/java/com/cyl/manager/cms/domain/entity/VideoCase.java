package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

/**
 * 视频案例对象 cms_video_case
 *
 * <p>视频数据存放在七牛云对象存储，库里存 key 不存 URL，
 * 展示时经 {@code StorageRouter.getUrl()} 生成地址（见 AGENTS.md §7）。
 *
 * @author weile
 */
@Data
@TableName("cms_video_case")
public class VideoCase extends BaseAudit {
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 所属系列，对应 cms_video_category.id */
    @Excel(name = "所属系列")
    private Long categoryId;

    /** 标题 */
    @Excel(name = "标题")
    private String title;

    /** 简介/底部叠加文案 */
    @Excel(name = "简介")
    private String summary;

    /** 封面图（存 key） */
    @Excel(name = "封面图")
    private String coverUrl;

    /** 视频地址（存 key） */
    @Excel(name = "视频地址")
    private String videoUrl;

    /** 对象存储原始 key（删除/签名用） */
    private String videoKey;

    /** 时长（秒） */
    @Excel(name = "时长(秒)")
    private Integer duration;

    /** 视频宽（px） */
    private Integer width;

    /** 视频高（px） */
    private Integer height;

    /** 文件大小（字节） */
    @Excel(name = "文件大小")
    private Long sizeBytes;

    /** 角标文案，如 案例 */
    @Excel(name = "角标")
    private String tag;

    /** 是否置顶：0否 1是 */
    @Excel(name = "是否置顶")
    private Integer isTop;

    /** 排序，越小越前 */
    @Excel(name = "排序")
    private Integer sort;

    /** 上架状态：0下架 1上架 */
    @Excel(name = "上架状态")
    private Integer publishStatus;

    /** 播放量 */
    @Excel(name = "播放量")
    private Integer viewCount;

    /** 点赞数 */
    @Excel(name = "点赞数")
    private Integer likeCount;

    /** 收藏数 */
    @Excel(name = "收藏数")
    private Integer collectCount;

    /** 评论数（已通过审核） */
    @Excel(name = "评论数")
    private Integer commentCount;

    /** 下载是否需会员权限：0否 1是 */
    @Excel(name = "下载需会员")
    private Integer needVip;
}
