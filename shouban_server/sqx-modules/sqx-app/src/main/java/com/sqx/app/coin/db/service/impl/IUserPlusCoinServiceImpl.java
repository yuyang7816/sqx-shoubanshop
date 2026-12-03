package com.sqx.app.coin.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.coin.db.mapper.UserPlusCoinMapper;
import com.sqx.app.coin.db.service.IUserPlusCoinService;
import com.sqx.app.coin.domain.entity.UserPlusCoin;
import org.springframework.stereotype.Service;

@Service
public class IUserPlusCoinServiceImpl extends ServiceImpl<UserPlusCoinMapper, UserPlusCoin> implements IUserPlusCoinService {
}
