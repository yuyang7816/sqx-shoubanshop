package com.sqx.app.welfare.cdk.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.welfare.cdk.domain.bo.*;
import com.sqx.app.welfare.cdk.domain.vo.WelfareCdkAdminVo;

public interface WelfareCdkAdminService {

    IPage<WelfareCdkAdminVo> page(WelfareCdkAdminPageBo bo);

    WelfareCdkAdminVo info(WelfareCdkAdminInfoBo bo);

    void save(WelfareCdkAdminSaveBo bo);

    void update(WelfareCdkAdminUpdateBo bo);

    void delete(WelfareCdkAdminInfoBo bo);
}
