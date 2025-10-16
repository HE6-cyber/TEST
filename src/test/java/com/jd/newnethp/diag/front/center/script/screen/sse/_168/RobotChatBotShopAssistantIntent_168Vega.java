package com.jd.newnethp.diag.front.center.script.screen.sse._168;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.*;

/**
 * @author lijinzhao6
 * @description: 168导购意图前置处理
 * @date 2025/4/27 22:41
 */
public class RobotChatBotShopAssistantIntent_168Vega extends SingletonScript {


    private static final List<String> itemIdTextConfigs = new ArrayList<>();

    static {

        itemIdTextConfigs.addAll(Arrays.asList(
                "我已了解您的选品需求，结合您的购物偏好检索京东海量商品库，为您挑选最匹配的商品。  \n",
                "已接收到您的需求，我正在分析并结合实时商品数据，为您甄选最匹配的商品推荐清单。  \n",
                "我已开始为您定制专属推荐，根据您的需求，从海量商品库中匹配最适合您的优选好物。  \n",
                "我正在结合您的需求进行智能商品匹配，从众多优质商品中精选最适合您的产品。  \n",
                "嗯嗯，我了解您的商品挑选需求了，结合商品特点和偏好特征，为您定制商品推荐清单。  \n",
                "已经启动个性化推荐引擎，正在结合商品特性，为您筛选最匹配的优质商品推荐。  \n",
                "我明白您的需求啦，正在通过智能分析引擎，从海量商品库中为您精准匹配商品选择。  \n",
                "正在为您进行全方位商品搜索，基于您的选品需求，从京东商品库中筛选最符合的精品。  \n",
                "正在为您定制专属推荐方案，结合您的需求，从众多优质商品中精心挑选最适合您的产品。  \n",
                "好的，我明白您的需求了，正在分析和检索，从京东海量商品库中为您精选最匹配的商品。  \n"));
    }


    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatBotShopAssistantIntent_168Vega -> run:{}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();

        if (!binding.hasVariable("streamParam")) {
            logger.error("RobotChatBotShopAssistantIntent_168Vega streamParam is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ChatModelParam chatStreamParam = (ChatModelParam) binding.getVariable("streamParam");

        ChatModelStreamingResponse.Attachment attachment = null;
        if (!binding.hasVariable("attachment")) {
            logger.error("RobotChatBotShopAssistantIntent_168Vega attachmentItem is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        attachment = (ChatModelStreamingResponse.Attachment) binding.getVariable("attachment");
        ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);

        //算法业务节点，命中导购意图调用搜索接口
        if (attachment.getType().equals("sku_recommend")) {
            JSONObject contentJson = JSON.parseArray(attachment.getContent(), JSONObject.class).get(0);
            if (contentJson.containsKey("execute_source")) {
                List<String> strings = JsonUtil.parseArray(contentJson.getString("execute_source"), String.class);
                if (!strings.isEmpty() && strings.contains("nethp")) {
                    List<String> texts = itemIdTextConfigs;
                    Collections.shuffle(texts);
                    listener.onLLmTextEvent(texts.get(0));
                }
            }
        }

        return map;
    }
}
