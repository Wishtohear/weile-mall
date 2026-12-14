package com.cyl.manager.cms.convert;

import com.cyl.manager.cms.domain.entity.VideoCase;
import com.cyl.manager.cms.domain.vo.VideoCaseVO;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 视频案例 DO <=> VO
 *
 * @author weile
 */
@Mapper(componentModel = "spring")
public interface VideoCaseConvert {

    VideoCaseVO do2vo(VideoCase videoCase);

    List<VideoCaseVO> dos2vos(List<VideoCase> list);
}
