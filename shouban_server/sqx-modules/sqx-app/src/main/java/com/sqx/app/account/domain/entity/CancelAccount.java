package com.sqx.app.account.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_cancel_account")
public class CancelAccount {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String reason;

    private Integer status;

    private LocalDateTime applyTime;

    private LocalDateTime coolingEndTime;

    private LocalDateTime processTime;
}
