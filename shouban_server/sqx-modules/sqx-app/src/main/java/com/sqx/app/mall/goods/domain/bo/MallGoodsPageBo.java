package com.sqx.app.mall.goods.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MallGoodsPageBo extends PageParam {
    /** 商品分类 */
    private String category;
    /** 商品名称（管理端模糊筛选） */
    private String name;
    /** 关键词（名称/标签模糊搜索） */
    private String keyword;
    /** 排序字段：sales / price */
    private String sortField;
    /** 排序方向：asc / desc */
    private String sortOrder;
    /** 上下架状态：0下架 1上架（管理端筛选） */
    private Integer status;
}
