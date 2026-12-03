package com.sqx.app.collection.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CollectionToggleBo {
    @NotNull(message = "收藏类型不能为空")
    private Integer targetType;
    @NotNull(message = "收藏目标不能为空")
    private Long targetId;
}
