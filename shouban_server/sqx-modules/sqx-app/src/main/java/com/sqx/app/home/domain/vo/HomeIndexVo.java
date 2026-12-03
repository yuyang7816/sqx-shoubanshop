package com.sqx.app.home.domain.vo;

import com.sqx.app.base.banner.domain.vo.BannerVo;
import com.sqx.app.mall.goods.domain.vo.MallGoodsVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanPackVo;
import com.sqx.app.prize.plus.domain.vo.PrizePlusPackVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "首页聚合数据")
public class HomeIndexVo {

    @Schema(description = "首页轮播 Banner（classify=1）")
    private List<BannerVo> banners;

    @Schema(description = "金刚区导航（classify=2）")
    private List<BannerVo> navList;

    @Schema(description = "发货须知")
    private HomeDeliveryNoticeVo deliveryNotice;

    @Schema(description = "推广区块")
    private HomePromoBlocksVo promoBlocks;

    @Schema(description = "推荐 PLUS 赏套系")
    private List<PrizePlusPackVo> plusList;

    @Schema(description = "推荐一番赏套系")
    private List<PrizeFanPackVo> fanList;

    @Schema(description = "推荐商城商品")
    private List<MallGoodsVo> mallList;
}
