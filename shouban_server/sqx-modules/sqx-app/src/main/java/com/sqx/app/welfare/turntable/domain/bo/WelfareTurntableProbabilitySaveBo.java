package com.sqx.app.welfare.turntable.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class WelfareTurntableProbabilitySaveBo {
    @NotEmpty(message = "概率配置不能为空")
    private List<ProbabilityItem> items;

    @Data
    public static class ProbabilityItem {
        @NotNull(message = "奖品ID不能为空")
        private Long id;
        @NotNull(message = "概率不能为空")
        private BigDecimal probability;
    }
}
