package com.sqx.app.feedback.service;

import com.sqx.app.feedback.db.service.IFeedbackService;
import com.sqx.app.feedback.domain.bo.FeedbackAdminPageBo;
import com.sqx.app.feedback.domain.bo.FeedbackInfoBo;
import com.sqx.app.feedback.domain.bo.FeedbackSaveBo;
import com.sqx.app.feedback.domain.bo.FeedbackStatusBo;
import com.sqx.app.feedback.domain.entity.Feedback;
import com.sqx.app.feedback.service.impl.FeedbackServiceImpl;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FeedbackServiceTest extends BaseUnitTest {

    @InjectMocks
    private FeedbackServiceImpl feedbackService;

    @Mock
    private IFeedbackService iFeedbackService;
    @Mock
    private IUserService iUserService;

    @Test
    public void should_parse_opinion_json_to_content() {
        when(iFeedbackService.save(org.mockito.ArgumentMatchers.any(Feedback.class))).thenReturn(true);

        FeedbackSaveBo bo = new FeedbackSaveBo();
        bo.setContact("13800138000");
        bo.setOpinion("{\"score\":5,\"content\":\"界面显示错乱\",\"contact\":\"13800138000\"}");

        feedbackService.save(100L, bo);

        ArgumentCaptor<Feedback> captor = ArgumentCaptor.forClass(Feedback.class);
        verify(iFeedbackService).save(captor.capture());
        Feedback saved = captor.getValue();
        assertEquals(Long.valueOf(100L), saved.getUserId());
        assertEquals("界面显示错乱", saved.getContent());
        assertEquals("13800138000", saved.getContact());
        assertEquals(Integer.valueOf(0), saved.getStatus());
    }

    @Test(expected = BizException.class)
    public void should_reject_empty_content() {
        FeedbackSaveBo bo = new FeedbackSaveBo();
        bo.setContact("13800138000");
        feedbackService.save(100L, bo);
    }

    @Test
    public void should_update_feedback_status() {
        Feedback feedback = new Feedback();
        feedback.setId(1L);
        feedback.setStatus(0);
        when(iFeedbackService.getById(1L)).thenReturn(feedback);

        FeedbackStatusBo bo = new FeedbackStatusBo();
        bo.setId(1L);
        bo.setStatus(1);
        feedbackService.updateStatus(bo);

        ArgumentCaptor<Feedback> captor = ArgumentCaptor.forClass(Feedback.class);
        verify(iFeedbackService).updateById(captor.capture());
        assertEquals(Integer.valueOf(1), captor.getValue().getStatus());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_feedback_not_found() {
        when(iFeedbackService.getById(99L)).thenReturn(null);
        FeedbackInfoBo bo = new FeedbackInfoBo();
        bo.setId(99L);
        feedbackService.adminInfo(bo);
    }
}
