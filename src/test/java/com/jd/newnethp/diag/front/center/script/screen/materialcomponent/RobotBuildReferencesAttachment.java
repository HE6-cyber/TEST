package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 构建参考说明书卡片
 */
public class RobotBuildReferencesAttachment extends SingletonScript {




    @Override
    public Object run(Binding binding) {
        logger.info("RobotBuildReferencesAttachment -> run | binding:{}", JSON.toJSONString(binding));

        BusinessAttachment businessAttachment = (BusinessAttachment) binding.getVariable("businessAttachment");
        final JSONArray parseArray = JSON.parseArray(businessAttachment.getContent());
        final JSONObject jsonObject = (JSONObject) parseArray.get(0);

        Object quote = jsonObject.get("quote");
        if (Objects.isNull(quote)){
            return null;
        }
        final List<JSONObject> quoteList = JSON.parseArray(JSON.toJSONString(quote), JSONObject.class);
        if (CollectionUtil.isEmpty(quoteList)){
            return null;
        }
        for (JSONObject map : quoteList) {
            map.put("labelName", "参考来源");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("contentList", quoteList);
        return result;
    }





}
