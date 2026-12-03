package com.sqx.app.help.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.help.db.service.IHelpArticleService;
import com.sqx.app.help.db.service.IHelpCategoryService;
import com.sqx.app.help.domain.bo.HelpArticleInfoBo;
import com.sqx.app.help.domain.bo.HelpCategoryInfoBo;
import com.sqx.app.help.domain.bo.HelpCategorySaveBo;
import com.sqx.app.help.domain.entity.HelpArticle;
import com.sqx.app.help.domain.entity.HelpCategory;
import com.sqx.app.help.domain.vo.HelpCategoryVo;
import com.sqx.app.help.service.impl.HelpServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class HelpServiceTest extends BaseUnitTest {

    @InjectMocks
    private HelpServiceImpl helpService;

    @Mock
    private IHelpCategoryService iHelpCategoryService;
    @Mock
    private IHelpArticleService iHelpArticleService;

    @Test
    public void should_return_categories_with_articles() {
        HelpCategory category = new HelpCategory();
        category.setId(1L);
        category.setName("购物指南");
        category.setSort(1);

        HelpArticle article = new HelpArticle();
        article.setId(11L);
        article.setCategoryId(1L);
        article.setTitle("如何下单");
        article.setSort(1);

        when(iHelpCategoryService.list(org.mockito.ArgumentMatchers.<Wrapper<HelpCategory>>any()))
                .thenReturn(Collections.singletonList(category));
        when(iHelpArticleService.list(org.mockito.ArgumentMatchers.<Wrapper<HelpArticle>>any()))
                .thenReturn(Collections.singletonList(article));

        List<HelpCategoryVo> list = helpService.categoryList();

        assertEquals(1, list.size());
        assertEquals("购物指南", list.get(0).getName());
        assertEquals(1, list.get(0).getArticleList().size());
        assertEquals("如何下单", list.get(0).getArticleList().get(0).getTitle());
    }

    @Test
    public void should_return_article_info() {
        HelpArticle article = new HelpArticle();
        article.setId(11L);
        article.setCategoryId(1L);
        article.setTitle("如何下单");
        article.setContent("<p>正文</p>");
        when(iHelpArticleService.getById(11L)).thenReturn(article);

        HelpArticleInfoBo bo = new HelpArticleInfoBo();
        bo.setId(11L);

        assertEquals("如何下单", helpService.articleInfo(bo).getTitle());
        assertNotNull(helpService.articleInfo(bo).getContent());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_article_not_found() {
        when(iHelpArticleService.getById(99L)).thenReturn(null);
        HelpArticleInfoBo bo = new HelpArticleInfoBo();
        bo.setId(99L);
        helpService.articleInfo(bo);
    }

    @Test
    public void should_save_help_category() {
        HelpCategorySaveBo bo = new HelpCategorySaveBo();
        bo.setName("账户安全");
        bo.setSort(2);
        helpService.saveCategory(bo);
        verify(iHelpCategoryService).save(any(HelpCategory.class));
    }

    @Test(expected = BizException.class)
    public void should_reject_delete_category_with_articles() {
        HelpCategory category = new HelpCategory();
        category.setId(1L);
        when(iHelpCategoryService.getById(1L)).thenReturn(category);
        when(iHelpArticleService.count(any())).thenReturn(1L);

        HelpCategoryInfoBo bo = new HelpCategoryInfoBo();
        bo.setId(1L);
        helpService.deleteCategory(bo);
    }
}
