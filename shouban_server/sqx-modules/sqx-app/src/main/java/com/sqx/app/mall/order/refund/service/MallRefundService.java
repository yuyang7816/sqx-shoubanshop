package com.sqx.app.mall.order.refund.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundAdminPageBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundApplyBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundAuditBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundInfoBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundPageBo;
import com.sqx.app.mall.order.refund.domain.vo.MallRefundVo;

public interface MallRefundService {

    MallRefundVo apply(Long userId, MallRefundApplyBo bo);

    IPage<MallRefundVo> page(Long userId, MallRefundPageBo bo);

    MallRefundVo info(Long userId, MallRefundInfoBo bo);

    IPage<MallRefundVo> adminPage(MallRefundAdminPageBo bo);

    MallRefundVo adminInfo(MallRefundInfoBo bo);

    void audit(MallRefundAuditBo bo);
}
