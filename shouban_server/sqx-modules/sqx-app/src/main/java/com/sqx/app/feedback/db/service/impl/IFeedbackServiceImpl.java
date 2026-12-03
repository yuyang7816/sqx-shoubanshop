package com.sqx.app.feedback.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.feedback.db.mapper.FeedbackMapper;
import com.sqx.app.feedback.db.service.IFeedbackService;
import com.sqx.app.feedback.domain.entity.Feedback;
import org.springframework.stereotype.Service;

@Service
public class IFeedbackServiceImpl extends ServiceImpl<FeedbackMapper, Feedback> implements IFeedbackService {
}
