package com.sqx.app.prize.plus.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.prize.plus.domain.bo.*;
import com.sqx.app.prize.plus.domain.vo.PrizePlusDrawTierVo;
import com.sqx.app.prize.plus.domain.vo.PrizePlusItemVo;
import com.sqx.app.prize.plus.domain.vo.PrizePlusPackVo;
import com.sqx.app.prize.plus.domain.vo.WinBroadcastVo;

import java.util.List;

public interface PlusPrizeService {

    IPage<PrizePlusPackVo> page(PrizePlusPageBo bo);

    PrizePlusPackVo info(PrizePlusInfoBo bo);

    List<WinBroadcastVo> recentWins(PrizePlusInfoBo bo);

    void savePack(PrizePlusPackSaveBo bo);

    void updatePack(PrizePlusPackUpdateBo bo);

    void deletePack(PrizePlusInfoBo bo);

    void updatePackShelf(PrizePlusPackShelfBo bo);

    IPage<PrizePlusPackVo> adminPage(PrizePlusPageBo bo);

    PrizePlusPackVo adminInfo(PrizePlusInfoBo bo);

    void saveItem(PrizePlusItemSaveBo bo);

    void updateItem(PrizePlusItemUpdateBo bo);

    void deleteItem(PrizePlusItemInfoBo bo);

    List<PrizePlusItemVo> listItems(PrizePlusItemListBo bo);

    void saveProbability(PrizePlusProbabilitySaveBo bo);

    List<PrizePlusDrawTierVo> listDrawTiers(PrizePlusDrawTierListBo bo);

    void saveDrawTier(PrizePlusDrawTierSaveBo bo);

    void updateDrawTier(PrizePlusDrawTierUpdateBo bo);

    void deleteDrawTier(PrizePlusDrawTierDeleteBo bo);
}
