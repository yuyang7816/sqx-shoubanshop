package com.sqx.app.home.domain.vo;

import com.sqx.app.base.banner.domain.vo.BannerVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "首页推广区块")
public class HomePromoBlocksVo {

    @Schema(description = "左侧推广图（classify=3）")
    private BannerVo left;

    @Schema(description = "右侧推广图（classify=4 首条）")
    private BannerVo right;

    @Schema(description = "底部推广图（classify=4 首条）")
    private BannerVo bottom;
}
