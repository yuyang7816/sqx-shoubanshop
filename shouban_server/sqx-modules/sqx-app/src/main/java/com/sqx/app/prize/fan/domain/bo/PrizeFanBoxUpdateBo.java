package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class PrizeFanBoxUpdateBo {
    @NotNull(message = "箱ID不能为空")
    private Long boxId;
    @NotBlank(message = "请上传箱封面图")
    private String coverImageUrl;
}
