package com.sqx.app.help.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.help.db.service.IHelpArticleService;
import com.sqx.app.help.db.service.IHelpCategoryService;
import com.sqx.app.help.domain.bo.*;
import com.sqx.app.help.domain.entity.HelpArticle;
import com.sqx.app.help.domain.entity.HelpCategory;
import com.sqx.app.help.domain.vo.*;
import com.sqx.app.help.service.HelpService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HelpServiceImpl implements HelpService {

    @Resource
    private IHelpCategoryService iHelpCategoryService;
    @Resource
    private IHelpArticleService iHelpArticleService;

    @Override
    public List<HelpCategoryVo> categoryList() {
        List<HelpCategory> categories = iHelpCategoryService.list(new LambdaQueryWrapper<HelpCategory>()
                .orderByAsc(HelpCategory::getSort));
        if (categories.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> categoryIds = categories.stream().map(HelpCategory::getId).collect(Collectors.toList());
        List<HelpArticle> articles = iHelpArticleService.list(new LambdaQueryWrapper<HelpArticle>()
                .in(HelpArticle::getCategoryId, categoryIds)
                .orderByAsc(HelpArticle::getSort));
        Map<Long, List<HelpArticle>> articlesByCategory = articles.stream()
                .collect(Collectors.groupingBy(HelpArticle::getCategoryId));

        return categories.stream().map(cat -> {
            HelpCategoryVo vo = new HelpCategoryVo();
            vo.setId(cat.getId());
            vo.setName(cat.getName());
            List<HelpArticleBriefVo> articleList = articlesByCategory.getOrDefault(cat.getId(), Collections.emptyList())
                    .stream()
                    .map(article -> {
                        HelpArticleBriefVo brief = new HelpArticleBriefVo();
                        brief.setId(article.getId());
                        brief.setTitle(article.getTitle());
                        return brief;
                    })
                    .collect(Collectors.toList());
            vo.setArticleList(articleList);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public HelpArticleVo articleInfo(HelpArticleInfoBo bo) {
        HelpArticle article = requireArticle(bo.getId());
        HelpArticleVo vo = new HelpArticleVo();
        BeanUtils.copyProperties(article, vo);
        return vo;
    }

    @Override
    public void saveCategory(HelpCategorySaveBo bo) {
        HelpCategory category = new HelpCategory();
        category.setName(bo.getName().trim());
        category.setSort(defaultSort(bo.getSort()));
        iHelpCategoryService.save(category);
    }

    @Override
    public void updateCategory(HelpCategoryUpdateBo bo) {
        requireCategory(bo.getId());
        HelpCategory category = new HelpCategory();
        category.setId(bo.getId());
        category.setName(bo.getName().trim());
        category.setSort(defaultSort(bo.getSort()));
        iHelpCategoryService.updateById(category);
    }

    @Override
    public void deleteCategory(HelpCategoryInfoBo bo) {
        requireCategory(bo.getId());
        long articleCount = iHelpArticleService.count(new LambdaQueryWrapper<HelpArticle>()
                .eq(HelpArticle::getCategoryId, bo.getId()));
        if (articleCount > 0) {
            throw new BizException(AppError.HELP_CATEGORY_HAS_ARTICLES);
        }
        iHelpCategoryService.removeById(bo.getId());
    }

    @Override
    public IPage<HelpCategoryAdminVo> categoryPage(HelpCategoryPageBo bo) {
        Page<HelpCategory> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<HelpCategory> iPage = iHelpCategoryService.page(page, new LambdaQueryWrapper<HelpCategory>()
                .like(StringUtils.isNotBlank(bo.getName()), HelpCategory::getName, bo.getName())
                .orderByAsc(HelpCategory::getSort)
                .orderByDesc(HelpCategory::getId));
        if (CollectionUtils.isEmpty(iPage.getRecords())) {
            return PageUtil.copyPage(iPage, Collections.emptyList());
        }
        List<Long> categoryIds = iPage.getRecords().stream().map(HelpCategory::getId).collect(Collectors.toList());
        Map<Long, Long> articleCountMap = iHelpArticleService.list(new LambdaQueryWrapper<HelpArticle>()
                        .in(HelpArticle::getCategoryId, categoryIds))
                .stream()
                .collect(Collectors.groupingBy(HelpArticle::getCategoryId, Collectors.counting()));
        List<HelpCategoryAdminVo> voList = iPage.getRecords().stream().map(category -> {
            HelpCategoryAdminVo vo = new HelpCategoryAdminVo();
            BeanUtils.copyProperties(category, vo);
            vo.setArticleCount(articleCountMap.getOrDefault(category.getId(), 0L).intValue());
            return vo;
        }).collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public void saveArticle(HelpArticleSaveBo bo) {
        HelpCategory category = requireCategory(bo.getCategoryId());
        HelpArticle article = new HelpArticle();
        article.setCategoryId(category.getId());
        article.setTitle(bo.getTitle().trim());
        article.setContent(bo.getContent());
        article.setSort(defaultSort(bo.getSort()));
        iHelpArticleService.save(article);
    }

    @Override
    public void updateArticle(HelpArticleUpdateBo bo) {
        requireArticle(bo.getId());
        HelpCategory category = requireCategory(bo.getCategoryId());
        HelpArticle article = new HelpArticle();
        article.setId(bo.getId());
        article.setCategoryId(category.getId());
        article.setTitle(bo.getTitle().trim());
        article.setContent(bo.getContent());
        article.setSort(defaultSort(bo.getSort()));
        iHelpArticleService.updateById(article);
    }

    @Override
    public void deleteArticle(HelpArticleInfoBo bo) {
        requireArticle(bo.getId());
        iHelpArticleService.removeById(bo.getId());
    }

    @Override
    public IPage<HelpArticleAdminVo> articlePage(HelpArticlePageBo bo) {
        Page<HelpArticle> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<HelpArticle> iPage = iHelpArticleService.page(page, new LambdaQueryWrapper<HelpArticle>()
                .like(StringUtils.isNotBlank(bo.getTitle()), HelpArticle::getTitle, bo.getTitle())
                .eq(bo.getCategoryId() != null, HelpArticle::getCategoryId, bo.getCategoryId())
                .orderByAsc(HelpArticle::getSort)
                .orderByDesc(HelpArticle::getId));
        Map<Long, HelpCategory> categoryMap = loadCategoryMap(iPage.getRecords());
        List<HelpArticleAdminVo> voList = iPage.getRecords().stream()
                .map(article -> toAdminArticleVo(article, categoryMap.get(article.getCategoryId())))
                .collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public HelpArticleAdminVo adminArticleInfo(HelpArticleInfoBo bo) {
        HelpArticle article = requireArticle(bo.getId());
        HelpCategory category = iHelpCategoryService.getById(article.getCategoryId());
        return toAdminArticleVo(article, category);
    }

    private HelpCategory requireCategory(Long id) {
        HelpCategory category = iHelpCategoryService.getById(id);
        if (category == null) {
            throw new BizException(AppError.HELP_CATEGORY_NOT_FOUND);
        }
        return category;
    }

    private HelpArticle requireArticle(Long id) {
        HelpArticle article = iHelpArticleService.getById(id);
        if (article == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return article;
    }

    private int defaultSort(Integer sort) {
        return sort == null ? 0 : sort;
    }

    private Map<Long, HelpCategory> loadCategoryMap(List<HelpArticle> articles) {
        if (CollectionUtils.isEmpty(articles)) {
            return Collections.emptyMap();
        }
        List<Long> categoryIds = articles.stream().map(HelpArticle::getCategoryId).distinct().collect(Collectors.toList());
        return iHelpCategoryService.listByIds(categoryIds).stream()
                .collect(Collectors.toMap(HelpCategory::getId, category -> category, (a, b) -> a));
    }

    private HelpArticleAdminVo toAdminArticleVo(HelpArticle article, HelpCategory category) {
        HelpArticleAdminVo vo = new HelpArticleAdminVo();
        BeanUtils.copyProperties(article, vo);
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        return vo;
    }
}
