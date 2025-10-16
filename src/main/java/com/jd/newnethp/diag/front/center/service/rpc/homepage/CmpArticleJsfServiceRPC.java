package com.jd.newnethp.diag.front.center.service.rpc.homepage;

import com.jd.cmp.soa.ugc.dto.ArticleDTO;
import com.jd.cmp.soa.ugc.param.ArticleParam;

import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-09-18 15:21
 */
public interface CmpArticleJsfServiceRPC {
    /**
     * 查询文章列表
     * @param articlParam
     * @return
     */
    List<ArticleDTO> queryArticles(ArticleParam articlParam);
}
