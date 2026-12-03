package com.sqx.app.mall.order.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MallOrderAdminPageBo extends PageParam {
    /** 订单号（精确匹配） */
    private String orderNo;
    /** 商品名称（模糊筛选） */
    private String goodsName;
    /** 订单状态：0待支付 1待发货 2已发货 3已完成 4已取消 */
    private Integer status;
    /** 配送方式：1快递 2入赏袋 */
    private Integer deliveryType;
    /** 仅看用户已提醒发货的待发货订单 */
    private Boolean shipRemindOnly;
    /** 用户手机号（精确匹配） */
    private String userPhone;
}
