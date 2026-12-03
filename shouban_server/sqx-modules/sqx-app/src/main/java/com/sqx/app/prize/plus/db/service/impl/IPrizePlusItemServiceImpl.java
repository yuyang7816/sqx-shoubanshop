package com.sqx.app.prize.plus.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.prize.plus.db.mapper.PrizePlusItemMapper;
import com.sqx.app.prize.plus.db.service.IPrizePlusItemService;
import com.sqx.app.prize.plus.domain.entity.PrizePlusItem;
import org.springframework.stereotype.Service;

@Service
public class IPrizePlusItemServiceImpl extends ServiceImpl<PrizePlusItemMapper, PrizePlusItem> implements IPrizePlusItemService {

    @Override
    public boolean deductStock(Long itemId, int deductQty) {
        if (itemId == null || deductQty <= 0) {
            return false;
        }
        return baseMapper.deductStock(itemId, deductQty) > 0;
    }
}
