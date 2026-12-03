package com.sqx.app.welfare.task.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WelfareTaskAdminVo {
    private Long id;
    private String title;
    private String iconUrl;
    private String description;
    /** 1超神 2秋之日常 3每周 */
    private Integer category;
    private Integer sortOrder;
    private String taskCode;
    /** 1PLUS币 2转盘次数 3优惠券 */
    private Integer rewardType;
    private String rewardValue;
    private Integer dailyLimit;
    private LocalDateTime createTime;
}
