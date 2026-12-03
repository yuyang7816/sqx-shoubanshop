package com.sqx.app.welfare.task.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.welfare.task.domain.bo.*;
import com.sqx.app.welfare.task.domain.vo.WelfareTaskAdminVo;

public interface WelfareTaskAdminService {

    IPage<WelfareTaskAdminVo> page(WelfareTaskAdminPageBo bo);

    WelfareTaskAdminVo info(WelfareTaskAdminInfoBo bo);

    void save(WelfareTaskAdminSaveBo bo);

    void update(WelfareTaskAdminUpdateBo bo);

    void delete(WelfareTaskAdminInfoBo bo);
}
