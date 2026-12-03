package com.sqx.app.welfare.task.domain.vo;

import lombok.Data;

@Data
public class WelfareTaskCategoryVo {
    /** 固定类型编号：1超神 2秋之日常 3每周 */
    private Integer id;
    private String name;
    private Integer sortOrder;
}
