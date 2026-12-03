package com.sqx.app.welfare.task.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.welfare.task.db.mapper.WelfareUserTaskMapper;
import com.sqx.app.welfare.task.db.service.IWelfareUserTaskService;
import com.sqx.app.welfare.task.domain.entity.WelfareUserTask;
import org.springframework.stereotype.Service;

@Service
public class IWelfareUserTaskServiceImpl extends ServiceImpl<WelfareUserTaskMapper, WelfareUserTask> implements IWelfareUserTaskService {
}
