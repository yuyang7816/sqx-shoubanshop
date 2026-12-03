package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class PrizeFanBoxSaveBo {
    @NotNull(message = "套系ID不能为空")
    private Long packId;
    @NotBlank(message = "请上传箱封面图")
    private String coverImageUrl;
}
