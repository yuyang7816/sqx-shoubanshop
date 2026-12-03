package com.sqx.app.welfare.house.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.welfare.house.db.mapper.WelfareHouseMapper;
import com.sqx.app.welfare.house.db.service.IWelfareHouseService;
import com.sqx.app.welfare.house.domain.entity.WelfareHouse;
import org.springframework.stereotype.Service;

@Service
public class IWelfareHouseServiceImpl extends ServiceImpl<WelfareHouseMapper, WelfareHouse> implements IWelfareHouseService {
}
