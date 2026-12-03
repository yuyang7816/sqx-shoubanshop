package com.sqx.app.cabinet.bag.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class CabinetBagAdminPageBo extends PageParam {

    /** 用户手机号（精确匹配） */
    private String userPhone;

    /** 赏品名称（模糊筛选） */
    private String name;

    /** 赏品类型：1现货 2预售 */
    private Integer goodsType;

    /** 来源：1商城入袋 2PLUS赏 3一番赏 4赏屋 */
    private Integer source;

    /** 状态：0在袋 1已申请发货 2已入魔王柜 3已发货 */
    private Integer status;
}
