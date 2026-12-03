package com.sqx.app.prize.fan.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class PrizeFanBoxVo {
    private Long id;
    private Long packId;
    private Integer boxNo;
    private Integer status;
    /** 0禁用 1启用 */
    private Integer enabled;
	private Integer remainTotal;
	private String coverImageUrl;
	private Integer userDrawCount;
	private List<PrizeFanItemVo> items;
}
