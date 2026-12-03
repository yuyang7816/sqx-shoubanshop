package com.sqx.app.welfare.task.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WelfareTaskAdminPageBo extends PageParam {
    /** 任务标题（模糊筛选） */
    private String title;
    /** 任务编码（精确筛选） */
    private String taskCode;
    /** 奖励类型：1PLUS币 2转盘次数 3优惠券 */
    private Integer rewardType;
    /** 任务类型：1超神 2秋之日常 3每周 */
    private Integer category;
}
