package com.jd.newnethp.diag.front.center.service.rpc.homepage.Impl;

import com.jd.cmp.soa.ugc.dto.ArticleDTO;
import com.jd.cmp.soa.ugc.param.ArticleParam;
import com.jd.cmp.soa.ugc.service.ArticleExportService;
import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.homepage.CmpArticleJsfServiceRPC;
import com.jd.shorturl.exceptions.BussinessException;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.lang3.StringUtils;
import com.jd.cmp.soa.ugc.common.JsfResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import com.jd.cmp.soa.ugc.common.Pagination;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author lijingyi30
 * @date 2023-09-18 15:22
 */
@Service
public class CmpArticleJsfServiceRPCImpl implements CmpArticleJsfServiceRPC {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ArticleExportService articleExportService;

    @Override
    @JProfiler(jKey = "CmpArticleJsfServiceRPCImpl.queryArticles", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ArticleDTO> queryArticles(ArticleParam articlParam) {
        logger.info("CmpArticleJsfServiceRPCImpl.queryArticles入参articlParam={}", JSON.toJSONString(articlParam));
        List<ArticleDTO> result=new ArrayList<>();
        Boolean enableCache = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DiagOrderConstants.ENABLE_ARTICLE_CACHE_KEY, false);
        if(enableCache) {
            String articleStr = jimRedisService.get(DiagOrderConstants.ARTICLE_CACHE_KEY);
            logger.info("articleStr val={}", JSON.toJSONString(articleStr));
            if (StringUtils.isNotBlank(articleStr)) {
                return JsonUtil.parseArray(articleStr, ArticleDTO.class);
            }
        }
        try {
            JsfResult<Pagination<ArticleDTO>> response = articleExportService.queryArticles(articlParam);
            logger.info("CmpArticleJsfServiceRPCImpl.queryArticles response value={}", JSON.toJSONString(response));
            if (null != response && response.isSuccess() && response.getData() != null) {
                result = response.getData().getData();
                if (!CollectionUtils.isEmpty(result)) {
                    String articleJson = JsonUtil.toJSONString(result);
                    jimRedisService.setEx(DiagOrderConstants.ARTICLE_CACHE_KEY, articleJson, 60, TimeUnit.MINUTES);
                    return result;
                }
            }
        }catch (Exception ex){
            logger.error("queryArticles fail,return empty val,exception is ",ex);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return result;
    }


}
