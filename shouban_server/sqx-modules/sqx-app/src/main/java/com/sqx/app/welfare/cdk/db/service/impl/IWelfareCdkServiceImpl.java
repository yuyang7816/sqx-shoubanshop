package com.sqx.app.welfare.cdk.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.welfare.cdk.db.mapper.WelfareCdkMapper;
import com.sqx.app.welfare.cdk.db.service.IWelfareCdkService;
import com.sqx.app.welfare.cdk.domain.entity.WelfareCdk;
import org.springframework.stereotype.Service;

@Service
public class IWelfareCdkServiceImpl extends ServiceImpl<WelfareCdkMapper, WelfareCdk> implements IWelfareCdkService {
}
