package com.sqx.app.account.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.account.db.mapper.CancelAccountMapper;
import com.sqx.app.account.db.service.ICancelAccountService;
import com.sqx.app.account.domain.entity.CancelAccount;
import org.springframework.stereotype.Service;

@Service
public class ICancelAccountServiceImpl extends ServiceImpl<CancelAccountMapper, CancelAccount> implements ICancelAccountService {
}
