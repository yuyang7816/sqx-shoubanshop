package com.sqx.app.referral.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.referral.user.domain.vo.ReferralInviteWxacodeVo;
import com.sqx.app.referral.user.domain.vo.ReferralInviteUserVo;
import com.sqx.app.referral.commission.domain.vo.ReferralListVo;
import com.sqx.app.referral.user.domain.bo.ReferralUserCommissionInfoBo;
import com.sqx.app.referral.user.domain.bo.ReferralUserCommissionUpdateBo;
import com.sqx.app.referral.user.domain.vo.ReferralDataVo;
import com.sqx.app.referral.user.domain.vo.ReferralLawyerVo;
import com.sqx.app.referral.user.domain.vo.ReferralUserCommissionVo;


/**
 * 用户佣金 服务类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-04 14:44:53
 */
public interface ReferralUserCommissionService {

    ReferralUserCommissionVo info(Long userId);

    void updateInfo(ReferralUserCommissionUpdateBo referralUserCommissionUpdateBo);

    void delete(ReferralUserCommissionInfoBo referralUserCommissionInfoBo);

    /**
     * 商城订单完成后，按一二级比例发放邀请 PLUS 币奖励
     */
    void saveUserCommission(Long orderId);

    ReferralDataVo referralData(Long userId);

    IPage<ReferralInviteUserVo> referralUserList(Long userId);

    IPage<ReferralListVo> referralList(Long userId);

    ReferralLawyerVo lawyer();

    ReferralInviteWxacodeVo inviteWxacode(Long userId);
}
