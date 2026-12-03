package com.sqx.app.welfare.turntable.service;

import com.sqx.app.welfare.turntable.domain.bo.WelfareTurntableTypeUpdateBo;
import com.sqx.app.welfare.turntable.domain.vo.WelfareTurntableTypeVo;

import java.util.List;

public interface WelfareTurntableTypeService {

    List<WelfareTurntableTypeVo> listAll();

    void updateNames(WelfareTurntableTypeUpdateBo bo);

    void assertValidType(Integer turntableType);
}
