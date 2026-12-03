package com.sqx.app.welfare.cdk.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_welfare_cdk")
public class WelfareCdk implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String code;
    private Integer rewardType;
    private String rewardValue;
    private Integer totalCount;
    private Integer usedCount;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
}
