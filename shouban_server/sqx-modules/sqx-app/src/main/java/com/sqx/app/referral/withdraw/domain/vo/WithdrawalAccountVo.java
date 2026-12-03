package com.sqx.app.referral.withdraw.domain.vo;

import com.sqx.app.referral.withdraw.domain.entity.WithdrawalAccount;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-06-20 14:02:39
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class WithdrawalAccountVo extends WithdrawalAccount {

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;
}
