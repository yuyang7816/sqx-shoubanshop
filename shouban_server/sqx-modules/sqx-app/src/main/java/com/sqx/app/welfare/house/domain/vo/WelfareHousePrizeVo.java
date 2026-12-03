package com.sqx.app.welfare.house.domain.vo;

import lombok.Data;

@Data
public class WelfareHousePrizeVo {
    private Long id;
    private Long houseId;
    private Long demonItemId;
    private String prizeName;
    private String prizeImage;
    /** 中奖用户 ID */
    private Long winnerUserId;
    /** 中奖用户昵称（详情展示） */
    private String winnerUserName;
    /** 中奖用户头像（详情展示） */
    private String winnerAvatar;
}
