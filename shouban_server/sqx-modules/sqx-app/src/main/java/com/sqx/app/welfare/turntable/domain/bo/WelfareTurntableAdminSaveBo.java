package com.sqx.app.welfare.turntable.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class WelfareTurntableAdminSaveBo {
    @NotBlank(message = "奖品名称不能为空")
    private String name;
    private String prizeImage;
    @NotNull(message = "奖品类型不能为空")
    private Integer prizeType;
    @NotBlank(message = "奖品数值不能为空")
    private String prizeValue;
    /** 中奖概率（百分比），如 25.5 表示 25.5% */
    private BigDecimal probability;
    private Integer sort;
    /** 1秋之 2超神 3每周 */
    @NotNull(message = "转盘类型不能为空")
    private Integer turntableType;
}
