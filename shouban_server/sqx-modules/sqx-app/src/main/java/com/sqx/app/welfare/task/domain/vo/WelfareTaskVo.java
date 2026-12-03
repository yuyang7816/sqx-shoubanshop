package com.sqx.app.welfare.task.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WelfareTaskVo {
    private Long id;
    private String title;
    private String iconUrl;
    private String description;
    /** 1超神 2秋之日常 3每周 */
    private Integer category;
    private Integer sortOrder;
    private String taskCode;
    private Integer rewardType;
    private String rewardValue;
    /** 展示用奖励文案 */
    private String rewardLabel;
    private Integer dailyLimit;
    /** 0未完成 1待领取 2已完成 */
    private Integer status;
    /** 是否未解锁（需完成上一阶段） */
    private Boolean locked;
    private LocalDateTime completeTime;
}
