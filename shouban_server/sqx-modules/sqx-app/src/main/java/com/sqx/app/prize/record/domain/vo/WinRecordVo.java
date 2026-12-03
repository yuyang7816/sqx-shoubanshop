package com.sqx.app.prize.record.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WinRecordVo {
    private Long id;
    /** 1PLUS 2一番赏 3赏屋 4转盘 */
    private Integer source;
    /** 来源中文名 */
    private String sourceName;
    private String prizeName;
    private String prizeImage;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
