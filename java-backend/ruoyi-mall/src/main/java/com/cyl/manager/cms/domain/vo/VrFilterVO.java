package com.cyl.manager.cms.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * VR 筛选维度选项视图对象
 *
 * @author weile
 */
@Data
public class VrFilterVO {
    /** 维度编码 */
    private String code;
    /** 维度名称 */
    private String name;

    /** 二级取值列表 */
    private List<VrFilterOption> options;

    @Data
    public static class VrFilterOption {
        private String value;
        private String label;
    }
}
