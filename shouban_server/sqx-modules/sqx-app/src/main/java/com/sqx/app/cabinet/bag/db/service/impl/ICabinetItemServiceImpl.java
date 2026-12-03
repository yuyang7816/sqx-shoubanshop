package com.sqx.app.cabinet.bag.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.cabinet.bag.db.mapper.CabinetItemMapper;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.bag.domain.entity.CabinetItem;
import org.springframework.stereotype.Service;

@Service
public class ICabinetItemServiceImpl extends ServiceImpl<CabinetItemMapper, CabinetItem> implements ICabinetItemService {
}
