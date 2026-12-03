package com.sqx.app.wallet.transaction.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-13 15:12:03
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserWalletTransactionPageBo extends PageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户手机号（精确匹配）")
    private String userPhone;

    @Schema(description = "交易状态")
    private Integer status;

    @Schema(description = "交易类型")
    private Integer transactionType;
}
