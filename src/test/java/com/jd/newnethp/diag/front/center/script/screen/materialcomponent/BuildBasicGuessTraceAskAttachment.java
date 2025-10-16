package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName BuildBasicGuessTraceAskAttachment
 * @Author gaoyanguo3
 * @Description 基础的猜你想问卡
 * @Date 16:32 2025/6/20
 **/
public class BuildBasicGuessTraceAskAttachment extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        logger.info("BuildBasicGuessTraceAskAttachment.run binding={}",binding);
        List<String> guessTraceAsk = new ArrayList<>();
        if (binding.hasVariable("guessAskList")){
            guessTraceAsk = (List<String>) binding.getVariable("guessAskList");
        }
        if (CollectionUtil.isEmpty(guessTraceAsk)){
            logger.info("BuildBasicGuessTraceAskAttachment.run guessTraceAsk为空");
            return null;
        }
        List<Map<String, Object>> traceQues = new ArrayList<>();
        for (String ques : guessTraceAsk) {
            Map<String, Object> quesObj = new HashMap<>();
            quesObj.put("text", ques);
            quesObj.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/260485/10/24509/2727/67be8d51F7e5b43fe/175b43841f31b32b.png");
            traceQues.add(quesObj);
        }
        JSONObject dataObj = new JSONObject();
        dataObj.put("title", "您还可以这样问");
        dataObj.put("list", traceQues);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "guessTrackAsk");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", dataObj);
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }
}
