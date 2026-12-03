package com.sqx.app.feedback.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.feedback.domain.bo.FeedbackAdminPageBo;
import com.sqx.app.feedback.domain.bo.FeedbackInfoBo;
import com.sqx.app.feedback.domain.bo.FeedbackSaveBo;
import com.sqx.app.feedback.domain.bo.FeedbackStatusBo;
import com.sqx.app.feedback.domain.vo.FeedbackVo;

public interface FeedbackService {

    void save(Long userId, FeedbackSaveBo bo);

    IPage<FeedbackVo> adminPage(FeedbackAdminPageBo bo);

    FeedbackVo adminInfo(FeedbackInfoBo bo);

    void updateStatus(FeedbackStatusBo bo);

    void delete(FeedbackInfoBo bo);
}
