package com.sqx.app.prize.plus.domain.bo;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PrizePlusProbabilitySaveBo {
    @NotNull(message = "套系ID不能为空")
    private Long packId;
    @NotEmpty(message = "概率配置不能为空")
    @Valid
    private List<ProbabilityItem> items;

    @Data
    public static class ProbabilityItem {
        @NotNull(message = "奖品ID不能为空")
        private Long id;
        /** 中奖概率（%） */
        @NotNull(message = "概率不能为空")
        private BigDecimal probability;
    }
}
