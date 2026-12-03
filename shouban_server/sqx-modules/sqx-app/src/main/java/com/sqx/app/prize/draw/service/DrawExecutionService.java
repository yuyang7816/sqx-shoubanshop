package com.sqx.app.prize.draw.service;

import com.sqx.app.prize.draw.domain.entity.DrawOrder;

public interface DrawExecutionService {

    void executeDraw(DrawOrder order);
}
