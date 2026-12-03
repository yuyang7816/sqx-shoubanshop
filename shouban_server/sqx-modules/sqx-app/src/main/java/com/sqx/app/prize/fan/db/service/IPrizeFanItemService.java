package com.sqx.app.prize.fan.db.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.app.prize.fan.domain.entity.PrizeFanItem;

public interface IPrizeFanItemService extends IService<PrizeFanItem> {

    /**
     * 乐观锁扣减库存。
     *
     * @return true 扣减成功
     */
    boolean deductRemainQty(Long itemId, int deductQty);
}
