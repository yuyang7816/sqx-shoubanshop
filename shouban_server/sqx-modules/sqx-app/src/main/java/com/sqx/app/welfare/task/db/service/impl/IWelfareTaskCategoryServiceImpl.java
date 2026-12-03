package com.sqx.app.welfare.task.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.welfare.task.db.mapper.WelfareTaskCategoryMapper;
import com.sqx.app.welfare.task.db.service.IWelfareTaskCategoryService;
import com.sqx.app.welfare.task.domain.entity.WelfareTaskCategory;
import org.springframework.stereotype.Service;

@Service
public class IWelfareTaskCategoryServiceImpl
        extends ServiceImpl<WelfareTaskCategoryMapper, WelfareTaskCategory>
        implements IWelfareTaskCategoryService {
}
