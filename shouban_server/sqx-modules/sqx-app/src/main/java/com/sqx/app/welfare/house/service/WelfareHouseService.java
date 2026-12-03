package com.sqx.app.welfare.house.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.welfare.house.domain.bo.*;
import com.sqx.app.welfare.house.domain.vo.WelfareHouseVo;

public interface WelfareHouseService {

    IPage<WelfareHouseVo> page(Long userId, WelfareHousePageBo bo);

    WelfareHouseVo info(Long userId, WelfareHouseInfoBo bo);

    WelfareHouseVo create(Long userId, WelfareHouseCreateBo bo);

    void join(Long userId, WelfareHouseJoinBo bo);

    IPage<WelfareHouseVo> myCreated(Long userId, WelfareHouseMyCreatedBo bo);

    /** 玩家赏屋创建者手动开奖 */
    WelfareHouseVo drawByCreator(Long userId, WelfareHouseDrawBo bo);

    IPage<WelfareHouseVo> adminPage(WelfareHouseAdminPageBo bo);

    WelfareHouseVo adminInfo(WelfareHouseInfoBo bo);

    WelfareHouseVo adminSave(WelfareHouseAdminSaveBo bo);

    void adminUpdate(WelfareHouseAdminUpdateBo bo);

    void adminDelete(WelfareHouseInfoBo bo);

    WelfareHouseVo adminDraw(WelfareHouseAdminDrawBo bo);

    /** 定时开奖：扫描并执行已到期的赏屋开奖 */
    void drawDueTimedHouses();

    /** 单个赏屋到期则自动开奖 */
    void autoDrawHouseIfDue(Long houseId);
}
