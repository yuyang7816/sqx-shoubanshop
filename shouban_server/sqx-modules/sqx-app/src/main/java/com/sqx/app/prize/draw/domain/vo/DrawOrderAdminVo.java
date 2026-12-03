package com.sqx.app.prize.draw.domain.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端抽奖订单 VO，补充用户/套系/箱信息
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DrawOrderAdminVo extends DrawOrderVo {

    private Long userId;

    private String userName;

    private String userPhone;

    private String packName;

    private Integer boxNo;
}
