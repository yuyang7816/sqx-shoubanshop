package com.sqx.app.welfare.cdk.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.welfare.cdk.db.mapper.WelfareCdkRecordMapper;
import com.sqx.app.welfare.cdk.db.service.IWelfareCdkRecordService;
import com.sqx.app.welfare.cdk.domain.entity.WelfareCdkRecord;
import org.springframework.stereotype.Service;

@Service
public class IWelfareCdkRecordServiceImpl extends ServiceImpl<WelfareCdkRecordMapper, WelfareCdkRecord> implements IWelfareCdkRecordService {
}
