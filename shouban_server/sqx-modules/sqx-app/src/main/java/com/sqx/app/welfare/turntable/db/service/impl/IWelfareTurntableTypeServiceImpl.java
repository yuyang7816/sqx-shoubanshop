package com.sqx.app.welfare.turntable.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.welfare.turntable.db.mapper.WelfareTurntableTypeMapper;
import com.sqx.app.welfare.turntable.db.service.IWelfareTurntableTypeService;
import com.sqx.app.welfare.turntable.domain.entity.WelfareTurntableType;
import org.springframework.stereotype.Service;

@Service
public class IWelfareTurntableTypeServiceImpl
        extends ServiceImpl<WelfareTurntableTypeMapper, WelfareTurntableType>
        implements IWelfareTurntableTypeService {
}
