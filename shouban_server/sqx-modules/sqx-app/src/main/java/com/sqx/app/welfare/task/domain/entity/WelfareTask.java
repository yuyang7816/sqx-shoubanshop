package com.sqx.app.welfare.task.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_welfare_task")
public class WelfareTask implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String title;
    private String iconUrl;
    private String description;
    /** 1超神 2秋之日常 3每周 */
    private Integer category;
    /** 同分类内排序 */
    private Integer sortOrder;
    private String taskCode;
    /** 1PLUS币 2转盘次数 3优惠券 */
    private Integer rewardType;
    private String rewardValue;
    private Integer dailyLimit;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
