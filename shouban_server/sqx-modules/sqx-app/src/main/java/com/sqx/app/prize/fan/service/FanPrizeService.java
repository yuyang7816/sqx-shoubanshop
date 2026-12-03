package com.sqx.app.prize.fan.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.prize.fan.domain.bo.*;
import com.sqx.app.prize.fan.domain.entity.PrizeFanBox;
import com.sqx.app.prize.fan.domain.entity.PrizeFanItem;
import com.sqx.app.prize.fan.domain.entity.PrizeFanPack;
import com.sqx.app.prize.fan.domain.vo.PrizeFanBoxVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanDrawTierVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanItemVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanPackVo;

import java.util.List;

public interface FanPrizeService {

    IPage<PrizeFanPackVo> page(PrizeFanPageBo bo);

    PrizeFanPackVo info(PrizeFanInfoBo bo);

    PrizeFanBoxVo boxInfo(PrizeFanBoxInfoBo bo, Long userId);

    List<PrizeFanBoxVo> boxList(PrizeFanBoxListBo bo);

    PrizeFanPack getOnShelfPack(Long packId);

    PrizeFanBox getAvailableBox(Long boxId);

    List<PrizeFanItem> listAvailableItems(Long boxId);

    int countUserDrawCount(Long userId, Long boxId);

    void savePack(PrizeFanPackSaveBo bo);

    void updatePack(PrizeFanPackUpdateBo bo);

    void deletePack(PrizeFanInfoBo bo);

    void updatePackShelf(PrizeFanPackShelfBo bo);

    IPage<PrizeFanPackVo> adminPage(PrizeFanPageBo bo);

    PrizeFanPackVo adminInfo(PrizeFanInfoBo bo);

    List<PrizeFanBoxVo> adminBoxList(PrizeFanBoxListBo bo);

    PrizeFanBoxVo adminBoxInfo(PrizeFanBoxInfoBo bo);

    void saveBox(PrizeFanBoxSaveBo bo);

    void updateBox(PrizeFanBoxUpdateBo bo);

    void deleteBox(PrizeFanBoxDeleteBo bo);

    void updateBoxEnabled(PrizeFanBoxEnabledBo bo);

    void saveItem(PrizeFanItemSaveBo bo);

    void updateItem(PrizeFanItemUpdateBo bo);

    void deleteItem(PrizeFanItemInfoBo bo);

    List<PrizeFanItemVo> listItems(PrizeFanItemListBo bo);

    List<PrizeFanDrawTierVo> listDrawTiers(PrizeFanDrawTierListBo bo);

    void saveDrawTier(PrizeFanDrawTierSaveBo bo);

    void updateDrawTier(PrizeFanDrawTierUpdateBo bo);

    void deleteDrawTier(PrizeFanDrawTierDeleteBo bo);
}
