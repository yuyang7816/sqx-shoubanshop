package com.sqx.app.prize.draw.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DrawOrderAdminPageBo extends PageParam {

    /** 订单号（精确匹配） */
    private String orderNo;

    /** 抽奖类型：1PLUS赏 2一番赏 */
    private Integer drawType;

    /** 订单状态：0待支付 1已支付 2已开奖 3已取消 */
    private Integer status;

    /** 套系名称（模糊匹配） */
    private String packName;

    /** 用户手机号（精确匹配） */
    private String userPhone;
}
