package com.sqx.app.prize.draw.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.prize.draw.domain.bo.DrawConfirmChoiceBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderAdminInfoBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderAdminPageBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderCreateBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderInfoBo;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.domain.vo.DrawOrderAdminVo;
import com.sqx.app.prize.draw.domain.vo.DrawOrderPreviewVo;
import com.sqx.app.prize.draw.domain.vo.DrawOrderVo;
import com.sqx.app.prize.draw.domain.vo.DrawResultVo;

import java.util.List;

public interface DrawOrderService {

    DrawOrderVo create(Long userId, DrawOrderCreateBo bo);

    DrawOrderPreviewVo preview(Long userId, DrawOrderCreateBo bo);

    DrawOrderVo info(Long userId, DrawOrderInfoBo bo);

    /** 查询已开奖订单的抽奖结果（须 status=已开奖） */
    DrawOrderVo result(Long userId, DrawOrderInfoBo bo);

    void confirmChoice(Long userId, DrawConfirmChoiceBo bo);

    /** 待用户处理的重复赏品（已开奖但未二选一） */
    List<DrawResultVo> listPendingDuplicates(Long userId);

    DrawOrder getByOrderNo(String orderNo);

    IPage<DrawOrderAdminVo> adminPage(DrawOrderAdminPageBo bo);

    DrawOrderAdminVo adminInfo(DrawOrderAdminInfoBo bo);
}
