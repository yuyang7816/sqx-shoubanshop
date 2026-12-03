package com.sqx.app.prize.plus.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PlusWinBroadcastRow {
    private String userName;
    private String grade;
    private LocalDateTime createTime;
}
