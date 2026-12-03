package com.sqx.app.welfare.task.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_welfare_user_task")
public class WelfareUserTask implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long taskId;
    /** 0未完成 1待领取 2已完成 */
    private Integer status;
    private LocalDate taskDate;
    private LocalDateTime completeTime;
}
