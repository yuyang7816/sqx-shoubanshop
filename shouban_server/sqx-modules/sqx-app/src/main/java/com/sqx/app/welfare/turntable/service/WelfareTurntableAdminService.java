package com.sqx.app.welfare.turntable.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.welfare.turntable.domain.bo.*;
import com.sqx.app.welfare.turntable.domain.vo.TurntablePrizeVo;

import java.util.List;

public interface WelfareTurntableAdminService {

    IPage<TurntablePrizeVo> page(WelfareTurntableAdminPageBo bo);

    List<TurntablePrizeVo> listAll(WelfareTurntableAdminPageBo bo);

    TurntablePrizeVo info(WelfareTurntableAdminInfoBo bo);

    void save(WelfareTurntableAdminSaveBo bo);

    void update(WelfareTurntableAdminUpdateBo bo);

    void delete(WelfareTurntableAdminInfoBo bo);

    void saveProbability(WelfareTurntableProbabilitySaveBo bo);
}
