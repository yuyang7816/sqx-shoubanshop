package com.sqx.app.welfare.task.service;

import com.sqx.app.welfare.task.domain.bo.WelfareTaskCategoryUpdateBo;
import com.sqx.app.welfare.task.domain.vo.WelfareTaskCategoryVo;

import java.util.List;

public interface WelfareTaskCategoryService {

    List<WelfareTaskCategoryVo> listAll();

    void updateNames(WelfareTaskCategoryUpdateBo bo);

    void assertValidCategory(Integer category);
}
