package com.sqx.app.cabinet.demon.service;

import com.sqx.app.cabinet.demon.domain.vo.DemonCabinetItemVo;

import java.util.List;

public interface DemonCabinetService {

    List<DemonCabinetItemVo> list(Long userId);

    long count(Long userId);

    int restore(Long userId, List<Long> itemIds);
}
