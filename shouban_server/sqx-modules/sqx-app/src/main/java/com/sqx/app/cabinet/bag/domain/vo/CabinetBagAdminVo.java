package com.sqx.app.cabinet.bag.domain.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端赏袋查询 VO，补充用户昵称/手机号
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CabinetBagAdminVo extends CabinetItemVo {

    private Long userId;

    private String userName;

    private String userPhone;
}
