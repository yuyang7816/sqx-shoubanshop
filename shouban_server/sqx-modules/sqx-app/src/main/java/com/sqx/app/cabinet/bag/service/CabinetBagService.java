package com.sqx.app.cabinet.bag.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.cabinet.bag.domain.bo.CabinetBagAdminInfoBo;
import com.sqx.app.cabinet.bag.domain.bo.CabinetBagAdminPageBo;
import com.sqx.app.cabinet.bag.domain.bo.CabinetListBo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetBagAdminDetailVo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetBagAdminVo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetCountVo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetItemVo;

import java.util.List;

public interface CabinetBagService {
    List<CabinetItemVo> list(Long userId, CabinetListBo bo);

    CabinetCountVo count(Long userId);

    int moveToDemon(Long userId, List<Long> itemIds);

    IPage<CabinetBagAdminVo> adminPage(CabinetBagAdminPageBo bo);

    CabinetBagAdminDetailVo adminInfo(CabinetBagAdminInfoBo bo);
}
