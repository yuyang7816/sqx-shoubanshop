package com.sqx.app.welfare.cdk.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WelfareCdkAdminVo {
    private Long id;
    private String code;
    /** 1PLUS币 2转盘次数 3优惠券 */
    private Integer rewardType;
    private String rewardValue;
    private Integer totalCount;
    private Integer usedCount;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    /** 0停用 1启用 */
    private Integer status;
}
