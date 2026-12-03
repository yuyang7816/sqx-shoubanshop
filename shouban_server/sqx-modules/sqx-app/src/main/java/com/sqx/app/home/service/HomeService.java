package com.sqx.app.home.service;

import com.sqx.app.home.domain.vo.HomeIndexVo;

public interface HomeService {

    /**
     * 首页聚合：Banner、导航、推荐 PLUS/一番赏/商城、发货须知
     */
    HomeIndexVo index();
}
