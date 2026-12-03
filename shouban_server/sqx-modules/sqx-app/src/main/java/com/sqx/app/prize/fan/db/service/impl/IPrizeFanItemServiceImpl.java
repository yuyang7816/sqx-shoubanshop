package com.sqx.app.prize.fan.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.prize.fan.db.mapper.PrizeFanItemMapper;
import com.sqx.app.prize.fan.db.service.IPrizeFanItemService;
import com.sqx.app.prize.fan.domain.entity.PrizeFanItem;
import org.springframework.stereotype.Service;

@Service
public class IPrizeFanItemServiceImpl extends ServiceImpl<PrizeFanItemMapper, PrizeFanItem> implements IPrizeFanItemService {

    @Override
    public boolean deductRemainQty(Long itemId, int deductQty) {
        if (itemId == null || deductQty <= 0) {
            return false;
        }
        return baseMapper.deductRemainQty(itemId, deductQty) > 0;
    }
}
