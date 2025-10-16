package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.ArrayList;
import java.util.List;

/**
 * @author lijinzhao6
 * @description: 构造猜你想问词卡片
 * @date 2025/4/21 14:18
 */
public class BuildGuessAskWordAttachment extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        logger.info("BuildGuessAskWordAttachment -> run | binding:{}", JSON.toJSONString(binding));

        if (!binding.hasVariable("words")) {
            logger.info("BuildGuessAskWordAttachment -> run | words is null");
            return null;
        }

        List<String> words = (List<String>) binding.getVariable("words");
        if (CollectionUtil.isEmpty(words)) {
            return null;
        }
        String query = (String) binding.getVariable("query");
        return buildGuessAskWordAttachment(words, query);
    }


    private JSONObject buildGuessAskWordAttachment(List<String> words, String query) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("textPrefix", "推荐“");
        jsonObject.put("textSuffix", "”的" + query);
        jsonObject.put("isMultiSelect", true);
        jsonObject.put("desc", "您可以选择或自由输入");
        List<JSONObject> itemList = new ArrayList<>();

        for (String word : words) {
            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("text", word);
            itemList.add(jsonObject1);
        }
        jsonObject.put("itemList", itemList);
        return jsonObject;
    }
}
