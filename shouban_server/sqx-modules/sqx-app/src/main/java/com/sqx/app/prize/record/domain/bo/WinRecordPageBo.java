package com.sqx.app.prize.record.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WinRecordPageBo extends PageParam {
    /** 来源筛选：1PLUS 2一番赏 3赏屋 4转盘，空=全部 */
    private Integer source;
}
