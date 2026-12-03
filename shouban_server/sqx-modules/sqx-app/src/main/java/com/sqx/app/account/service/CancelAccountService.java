package com.sqx.app.account.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.account.domain.bo.CancelAccountAdminPageBo;
import com.sqx.app.account.domain.bo.CancelAccountCommitBO;
import com.sqx.app.account.domain.bo.CancelAccountInfoBo;
import com.sqx.app.account.domain.bo.CancelAccountProcessBo;
import com.sqx.app.account.domain.vo.CancelAccountVo;

public interface CancelAccountService {

    /**
     * 用户提交注销申请
     */
    void commit(Long userId, CancelAccountCommitBO bo);

    IPage<CancelAccountVo> adminPage(CancelAccountAdminPageBo bo);

    CancelAccountVo adminInfo(CancelAccountInfoBo bo);

    void process(CancelAccountProcessBo bo);

    /**
     * 处理冷静期已结束的注销申请
     */
    void processExpiredCoolingRequests();
}
