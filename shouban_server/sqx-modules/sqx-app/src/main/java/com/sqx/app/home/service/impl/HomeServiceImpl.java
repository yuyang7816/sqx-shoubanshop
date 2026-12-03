package com.sqx.app.home.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.banner.domain.bo.BannerPageBo;
import com.sqx.app.base.banner.domain.vo.BannerVo;
import com.sqx.app.base.banner.service.BannerService;
import com.sqx.app.home.domain.vo.HomeDeliveryNoticeVo;
import com.sqx.app.home.domain.vo.HomeIndexVo;
import com.sqx.app.home.domain.vo.HomePromoBlocksVo;
import com.sqx.app.home.service.HomeService;
import com.sqx.app.mall.goods.domain.bo.MallGoodsPageBo;
import com.sqx.app.mall.goods.domain.vo.MallGoodsVo;
import com.sqx.app.mall.goods.service.MallGoodsService;
import com.sqx.app.prize.fan.domain.bo.PrizeFanPageBo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanPackVo;
import com.sqx.app.prize.fan.service.FanPrizeService;
import com.sqx.app.prize.plus.domain.bo.PrizePlusPageBo;
import com.sqx.app.prize.plus.domain.vo.PrizePlusPackVo;
import com.sqx.app.prize.plus.service.PlusPrizeService;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HomeServiceImpl implements HomeService {

    private static final int HOME_PLUS_LIMIT = 4;
    private static final int HOME_FAN_LIMIT = 3;
    private static final int HOME_MALL_LIMIT = 3;
    private static final String DEFAULT_DELIVERY_NOTICE =
            "现货商品按平台规则发货，预售商品以下单页说明为准。";

    @Resource
    private BannerService bannerService;
    @Resource
    private ISysConfigService iSysConfigService;
    @Resource
    private PlusPrizeService plusPrizeService;
    @Resource
    private FanPrizeService fanPrizeService;
    @Resource
    private MallGoodsService mallGoodsService;

    @Override
    public HomeIndexVo index() {
        HomeIndexVo vo = new HomeIndexVo();
        vo.setBanners(listBanner(1, 1L, 20L));
        vo.setNavList(listBanner(2, 1L, 20L));
        vo.setDeliveryNotice(buildDeliveryNotice());
        vo.setPromoBlocks(buildPromoBlocks());
        vo.setPlusList(listPlusPacks());
        vo.setFanList(listFanPacks());
        vo.setMallList(listMallGoods());
        return vo;
    }

    private List<BannerVo> listBanner(int classify, long page, long limit) {
        BannerPageBo bo = new BannerPageBo();
        bo.setClassify(classify);
        bo.setPage(page);
        bo.setLimit(limit);
        IPage<BannerVo> result = bannerService.pageInfo(bo, true);
        return safeRecords(result);
    }

    private HomeDeliveryNoticeVo buildDeliveryNotice() {
        HomeDeliveryNoticeVo notice = new HomeDeliveryNoticeVo();
        String content = iSysConfigService.getConfigValue("prot_delivery");
        notice.setContent(StringUtils.isNotBlank(content) ? content : DEFAULT_DELIVERY_NOTICE);
        return notice;
    }

    private HomePromoBlocksVo buildPromoBlocks() {
        List<BannerVo> leftList = listBanner(3, 1L, 1L);
        List<BannerVo> activityList = listBanner(4, 1L, 3L);

        HomePromoBlocksVo promoBlocks = new HomePromoBlocksVo();
        promoBlocks.setLeft(getAtOrDefault(leftList, 0));
        promoBlocks.setRight(getAtOrDefault(activityList, 0));
        promoBlocks.setBottom(getAtOrDefault(activityList, 1));
        return promoBlocks;
    }

    private BannerVo getAtOrDefault(List<BannerVo> list, int index) {
        if (CollectionUtils.isEmpty(list) || index >= list.size()) {
            BannerVo fallback = new BannerVo();
            fallback.setImageUrl("/static/logo.png");
            return fallback;
        }
        return list.get(index);
    }

    private List<PrizePlusPackVo> listPlusPacks() {
        PrizePlusPageBo bo = new PrizePlusPageBo();
        bo.setPage(1L);
        bo.setLimit(20L);
        IPage<PrizePlusPackVo> page = plusPrizeService.page(bo);
        return limitRecords(safeRecords(page), HOME_PLUS_LIMIT);
    }

    private List<PrizeFanPackVo> listFanPacks() {
        PrizeFanPageBo bo = new PrizeFanPageBo();
        bo.setPage(1L);
        bo.setLimit(20L);
        IPage<PrizeFanPackVo> page = fanPrizeService.page(bo);
        return limitRecords(safeRecords(page), HOME_FAN_LIMIT);
    }

    private List<MallGoodsVo> listMallGoods() {
        MallGoodsPageBo bo = new MallGoodsPageBo();
        bo.setPage(1L);
        bo.setLimit(20L);
        IPage<MallGoodsVo> page = mallGoodsService.pageInfo(bo, true);
        return limitRecords(safeRecords(page), HOME_MALL_LIMIT);
    }

    private <T> List<T> safeRecords(IPage<T> page) {
        if (page == null || page.getRecords() == null) {
            return Collections.emptyList();
        }
        return page.getRecords();
    }

    private <T> List<T> limitRecords(List<T> records, int maxSize) {
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }
        return records.stream().limit(maxSize).collect(Collectors.toList());
    }
}
