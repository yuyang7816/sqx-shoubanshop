package com.sqx.app.prize.plus.db.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.app.prize.plus.domain.entity.PrizePlusItem;

public interface IPrizePlusItemService extends IService<PrizePlusItem> {

    /**
     * 扣减赏品库存（仅 stock 非 null 时生效）。
     */
    boolean deductStock(Long itemId, int deductQty);
}
