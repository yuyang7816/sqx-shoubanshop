package com.sqx.app.coin.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.coin.db.mapper.UserPlusCoinMilestoneMapper;
import com.sqx.app.coin.db.service.IUserPlusCoinMilestoneService;
import com.sqx.app.coin.domain.entity.UserPlusCoinMilestone;
import org.springframework.stereotype.Service;

@Service
public class IUserPlusCoinMilestoneServiceImpl extends ServiceImpl<UserPlusCoinMilestoneMapper, UserPlusCoinMilestone>
        implements IUserPlusCoinMilestoneService {
}
