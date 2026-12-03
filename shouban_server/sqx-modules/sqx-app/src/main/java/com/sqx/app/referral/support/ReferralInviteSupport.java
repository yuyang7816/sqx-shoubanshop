package com.sqx.app.referral.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 邀请关系解析与上级邀请码校验。
 */
@Component
public class ReferralInviteSupport {

    @Resource
    private IUserService iUserService;

    public UserEntity resolveByInvitationCode(String invitationCode) {
        if (StringUtils.isBlank(invitationCode)) {
            return null;
        }
        UserEntity inviter = iUserService.getOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getInvitationCode, invitationCode.trim())
                .last("limit 1"));
        if (inviter == null || !Objects.equals(1, inviter.getStatus())) {
            return null;
        }
        return inviter;
    }

    /**
     * 注册时绑定上级：仅接受有效邀请码，排除自邀。
     */
    public String normalizeSuperiorInvitationCode(String rawCode, String registerPhone) {
        if (StringUtils.isBlank(rawCode)) {
            return null;
        }
        String code = rawCode.trim();
        UserEntity inviter = resolveByInvitationCode(code);
        if (inviter == null) {
            return null;
        }
        if (StringUtils.isNotBlank(registerPhone)
                && StringUtils.equals(registerPhone.trim(), StringUtils.trimToEmpty(inviter.getPhone()))) {
            return null;
        }
        return code;
    }
}
