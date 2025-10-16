package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.nethp.algorithm.engineering.search.export.domain.SearchResultDto;
import com.jd.nethp.algorithm.engineering.search.export.dto.ContentAggregation;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 构造科普文章推荐
 * @date 2025/4/1 11:27
 */
public class BuildArticleContentAttachment extends SingletonScript {

    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Autowired
    private ContentExportServiceRpc contentExportServiceRpc;

    @Override
    public Object run(Binding binding) {

        Map<String, Object> result = new HashMap<>();

        BusinessAttachment businessAttachment = (BusinessAttachment) binding.getVariable("businessAttachment");
        final JSONArray parseArray = JSON.parseArray(businessAttachment.getContent());
        final JSONObject jsonObject = (JSONObject) parseArray.get(0);

        if (!jsonObject.containsKey("search_input")) {
            return null;
        }

        List<String> strings = JSON.parseArray(jsonObject.getString("search_input"), String.class);
        if (CollectionUtil.isEmpty(strings)) {
            return null;
        }
        final SearchResultDto<ContentAggregation> chatBotArticle = algorithmServiceRpc.searchContentByKeyword(strings.get(0), "chatBotArticle", 1);
        final List<Map<String, Object>> data = chatBotArticle.getData().getData();
        if (CollectionUtil.isEmpty(data)) {
            return null;
        }
        final Map<String, Object> map = data.get(0);
        logger.info("BuildArticleContentAttachment -> buildRecommendResultChat map:{}", JSON.toJSONString(map));
        List<Map> contentList = buildContent(JSON.parseObject(JSON.toJSONString(map)));
        logger.info("BuildArticleContentAttachment -> buildRecommendResultChat | contentDetail:{}", JSON.toJSONString(contentList));
        result.put("contentList", contentList);
        return result;
    }


    private List<Map> buildContent(JSONObject contentJsonObject) {
        //contentNative 给前端页面卡片的正文封装，  queryContentDetail 内容中台
        Long tenantId = 287L;
        String contentId = contentJsonObject.getString("contentId");
        List<ContentDTO> contentDetailList = queryContentDetail(tenantId, Collections.singletonList(Long.valueOf(contentId)));
        if (CollectionUtil.isEmpty(contentDetailList)) {
            return null;
        }
        List<Map> contentList = new ArrayList<>();
        for (ContentDTO dto : contentDetailList) {
            Map<String, Object> contentMap = new HashMap<>();
            contentMap.put("labelName", "推荐文章");
            contentMap.put("title", dto.getContentName());
            contentMap.put("url", dto.getContentDetailUrl());
            contentList.add(contentMap);
            break;
        }

        return contentList;
    }


    private List<ContentDTO> queryContentDetail(Long tenantId, List<Long> contentIds) {
        if (CollectionUtil.isEmpty(contentIds)) {
            return null;
        }
        ContentParam contentParam = new ContentParam();
        contentParam.setTenantId(tenantId);
        contentParam.setContentIds(contentIds);
        contentParam.setPageNo(1);
        contentParam.setPageSize(contentIds.size());
        List<ContentDTO> list = contentExportServiceRpc.queryContentByIds(contentParam);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        //内容状态 1:上线 2:下线
        list.stream().filter(e -> e.getContentStatus() == 1).collect(Collectors.toList());
        return list;
    }


}
