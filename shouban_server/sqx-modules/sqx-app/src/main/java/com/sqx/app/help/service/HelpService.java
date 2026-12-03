package com.sqx.app.help.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.help.domain.bo.*;
import com.sqx.app.help.domain.vo.HelpArticleAdminVo;
import com.sqx.app.help.domain.vo.HelpArticleVo;
import com.sqx.app.help.domain.vo.HelpCategoryAdminVo;
import com.sqx.app.help.domain.vo.HelpCategoryVo;

import java.util.List;

public interface HelpService {

    List<HelpCategoryVo> categoryList();

    HelpArticleVo articleInfo(HelpArticleInfoBo bo);

    void saveCategory(HelpCategorySaveBo bo);

    void updateCategory(HelpCategoryUpdateBo bo);

    void deleteCategory(HelpCategoryInfoBo bo);

    IPage<HelpCategoryAdminVo> categoryPage(HelpCategoryPageBo bo);

    void saveArticle(HelpArticleSaveBo bo);

    void updateArticle(HelpArticleUpdateBo bo);

    void deleteArticle(HelpArticleInfoBo bo);

    IPage<HelpArticleAdminVo> articlePage(HelpArticlePageBo bo);

    HelpArticleAdminVo adminArticleInfo(HelpArticleInfoBo bo);
}
