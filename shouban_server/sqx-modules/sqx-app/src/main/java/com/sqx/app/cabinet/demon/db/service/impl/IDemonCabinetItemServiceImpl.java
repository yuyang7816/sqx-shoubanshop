package com.sqx.app.cabinet.demon.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.cabinet.demon.db.mapper.DemonCabinetItemMapper;
import com.sqx.app.cabinet.demon.db.service.IDemonCabinetItemService;
import com.sqx.app.cabinet.demon.domain.entity.DemonCabinetItem;
import org.springframework.stereotype.Service;

@Service
public class IDemonCabinetItemServiceImpl extends ServiceImpl<DemonCabinetItemMapper, DemonCabinetItem> implements IDemonCabinetItemService {
}
