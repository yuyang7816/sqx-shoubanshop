package com.sqx.app.welfare.house.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class WelfareHouseVo {
    private Long id;
    private String name;
    private String intro;
    private Integer houseType;
    private Integer roomType;
    /** 是否设置了房间密码（roomType=2 时为 true，不返回明文密码） */
    private Boolean hasPassword;
    private Integer openType;
    private LocalDateTime drawTime;
    private Long creatorId;
    private BigDecimal totalValue;
    private Integer joinCount;
    private Integer prizeCount;
    private Integer status;
    private LocalDateTime createTime;
    /** 创建者昵称（管理端展示） */
    private String creatorName;
    /** 创建者手机号（管理端展示） */
    private String creatorPhone;
    private Boolean joined;
    private List<WelfareHousePrizeVo> prizes;
    /** 参与用户列表（详情展示） */
    private List<WelfareHouseParticipantVo> participants;
}
