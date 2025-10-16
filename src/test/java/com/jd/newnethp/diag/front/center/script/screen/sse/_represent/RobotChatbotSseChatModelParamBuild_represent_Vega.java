package com.jd.newnethp.diag.front.center.script.screen.sse._represent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemConfigInfoCacheService;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 学术代表 模型参数个性化构建脚本
 */
public class RobotChatbotSseChatModelParamBuild_represent_Vega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private ScreenItemConfigInfoCacheService screenItemConfigInfoCacheService;

    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatbotSseChatModelParamBuild_represent_Vega.binding={}", JsonUtil.toJSONString(binding));
        ChatModelParam chatModelParam = (ChatModelParam) binding.getVariable("chatModelParam");
        logger.info("RobotChatbotSseChatModelParamBuild_represent_Vega chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");

        ScreenItemInfo templateItemInfo = screenItemConfigInfoCacheService.getScreenItemConfig(screenItemInfo.getScreenItemId());

        chatModelParam.setPreMessageId(chatMessage.getMid().toString());

        ChatModelParam.Parameter parameter = new ChatModelParam.Parameter();
        String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
        JSONObject customJsonData = new JSONObject();
        if (StringUtil.isNotBlank(customJsonData1)) {
            customJsonData = JsonUtil.parseObject(customJsonData1);
        }
        logger.info("RobotChatbotSseChatModelParamBuild_represent_Vega.buildStreamParam msg customJsonData：{}", customJsonData1);


        final Boolean markdown = templateItemInfo.getMarkdown();
        if (markdown) {
            parameter.setMarkdown_mode(true);
        }


        parameter.setSwitch_role(false);


        if (CollectionUtil.isEmpty(chatModelParam.getMessages())) {
            ChatModelParam.Message message = getMessage(chatMessage);
            chatModelParam.setMessages(Collections.singletonList(message));
        }
        Map<String, Object> parameterMap = screenItemInfo.getParameterMap();
        // routerCode
        String routerCode = (String) parameterMap.getOrDefault("routerCode",null);
        chatModelParam.setRouter_code(routerCode);
        // bizCode
        String bizCode = (String) parameterMap.getOrDefault("bizCode",null);
        chatModelParam.setBiz_code(bizCode);

        String knowledgeId = (String) parameterMap.getOrDefault("knowledgeId",null);

        String drugCompany = (String) parameterMap.getOrDefault("drugCompany",null);

        parameter.setYq_name(drugCompany);
        parameter.setKnowledge_scene(knowledgeId);



        chatModelParam.setParameter(parameter);

        logger.info("RobotChatbotSseChatModelParamBuild_represent_Vega.run chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        return chatModelParam;
    }




    @NotNull
    private ChatModelParam.Message getMessage(CommonChatMessage chatMessage) {
        ChatModelParam.Message message = new ChatModelParam.Message();
        String type = chatMessage.getBody().getType();

        switch (type) {
            case "text":
                message.setContent(chatMessage.getBody().getContent());
                break;
            case "image":
                String imgUrl = chatMessage.getBody().getUrl();
                if (StringUtil.isNotBlank(imgUrl)) {
                    List<Map> msgList = new ArrayList<>();
                    Map imgMsg = new HashMap();
                    imgMsg.put("type", "image_url");
                    Map urlMap = new HashMap();
                    urlMap.put("url", imgUrl);
                    imgMsg.put("image_url", urlMap);
                    msgList.add(imgMsg);
                    message.setContent(msgList);
                }
                break;
            case "template2":
                final String content = chatMessage.getBody().getContent();
                final JSONObject jsonObject = JSON.parseObject(content);
                final String text = jsonObject.getString("text");
                final String imgUrl1 = jsonObject.getString("imgUrl");
                if (StringUtil.isBlank(imgUrl1)) {
                    message.setContent(text);
                } else {
                    List<Map> msgList = new ArrayList<>();
                    Map txtMsg = new HashMap();
                    txtMsg.put("type", "text");
                    txtMsg.put("text", text);

                    Map imgMsg = new HashMap();
                    imgMsg.put("type", "image_url");
                    Map urlMap = new HashMap();
                    urlMap.put("url", imgUrl1);
                    imgMsg.put("image_url", urlMap);
                    msgList.add(txtMsg);
                    msgList.add(imgMsg);
                    message.setContent(msgList);
                }
            default:
                break;
        }
        logger.info("RobotChatbotSseChatModelParamBuild_173Vega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }


}
