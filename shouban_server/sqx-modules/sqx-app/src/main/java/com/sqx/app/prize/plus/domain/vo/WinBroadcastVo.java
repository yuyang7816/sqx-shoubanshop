package com.sqx.app.prize.plus.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WinBroadcastVo {
    /** 脱敏后的用户名 */
    private String userName;
    /** 欧皇款 / 隐藏款 */
    private String grade;
    private LocalDateTime createTime;
}
