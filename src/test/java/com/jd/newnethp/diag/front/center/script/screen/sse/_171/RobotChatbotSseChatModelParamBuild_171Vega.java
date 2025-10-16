package com.jd.newnethp.diag.front.center.script.screen.sse._171;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 171 模型参数个性化构建脚本
 */
public class RobotChatbotSseChatModelParamBuild_171Vega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;


    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatbotSseChatModelParamBuild_171Vega.binding={}", JsonUtil.toJSONString(binding));
        ChatModelParam chatModelParam = (ChatModelParam) binding.getVariable("chatModelParam");
        logger.info("RobotChatbotSseChatModelParamBuild_171Vega chatModelParam={}",JsonUtil.toJSONString(chatModelParam));
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String templateConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemInfo.getScreenItemId(), "");
        final ScreenItemInfo templateItemInfo = JSON.parseObject(templateConfig, ScreenItemInfo.class);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);

        ChatbotStreamRequestParam streamRequestParam = listener.getParam();

        ChatModelParam.Parameter parameter = new ChatModelParam.Parameter();
        final Boolean markdown = templateItemInfo.getMarkdown();
        if (markdown) {
            parameter.setMarkdown_mode(true);
            parameter.setOutputFormat("1. 尽可能使用 markdown 格式化段落、列表、表格和引号。\n" +
                    " 2.回答时先以正文形式开始，过程中根据需要使用二级和三级标题分隔回答的分点内容，如\"## 标题\"，禁止以任何标题形式作为整个回答的开头。\n" +
                    " 3.对于分点描述中的标题请使用加粗文本。\n" +
                    " 4.对于分点描述中需要强调的关键词请使用加粗文本，关键词必选是疾病词、症状词、产品词。例如：**阿莫西林胶囊**\n" +
                    " 5.列表使用单个换行符，段落使用双换行符。\n" +
                    " 6.使用 markdown 渲染搜索结果中给出的图像。\n" +
                    " 7.永远不要写 URL 或链接。");
        }

        String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();

        logger.info("RobotChatbotSseChatModelParamBuild_171Vega.buildStreamParam msg customJsonData：{}", customJsonData1);

        ChatbotStreamRequestParam param = listener.getParam();
        Map<String, Object> businessData = param.getBusinessData();
        if (businessData.containsKey("whiteList")){
            List<String> whiteList = (List<String>) businessData.getOrDefault("whiteList", new ArrayList<>());
            String whiteListStr = String.join(",", whiteList);
            parameter.setWhiteList(whiteListStr);
        }
        if (businessData.containsKey("blackList")){
            List<String> blackList = (List<String>) businessData.getOrDefault("blackList", new ArrayList<>());
            String blackListStr = String.join(",", blackList);
            parameter.setBlackList(blackListStr);
        }
        if (businessData.containsKey("message_history")){
            parameter.setMessage_history(businessData.get("message_history"));
        }

        parameter.setSwitch_role(false);



        if (CollectionUtil.isEmpty(chatModelParam.getMessages())) {
            AtomicBoolean containImgUrl = new AtomicBoolean(false);
            ChatModelParam.Message message   = getMessage(chatMessage,containImgUrl);
            chatModelParam.setMessages(Collections.singletonList(message));
            if (containImgUrl.get()){
                ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
                procedureId.setLlm_response("535");
                parameter.setProcedure_id(procedureId);
            }
        }


        String  routerCode = streamRequestParam.getRouterCode();
        if (StringUtil.isBlank(routerCode)){
            chatModelParam.setRouter_code("C_QYWeChat_Robot");
        }else {
            chatModelParam.setRouter_code(routerCode);
        }




        chatModelParam.setParameter(parameter);

        logger.info("RobotChatbotSseChatModelParamBuild_171Vega.run chatModelParam={}",JsonUtil.toJSONString(chatModelParam));
        return chatModelParam;
    }



    @NotNull
    private ChatModelParam.Message getMessage(CommonChatMessage chatMessage,AtomicBoolean containImgUrl) {
        ChatModelParam.Message message = new ChatModelParam.Message();
        String type = chatMessage.getBody().getType();

        switch (type) {
            case "text":
                message.setContent(chatMessage.getBody().getContent());
                break;
            case "image":
                String imgUrl = chatMessage.getBody().getUrl();
                if (StringUtil.isNotBlank(imgUrl)) {
                    containImgUrl.set(true);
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
                    containImgUrl.set(true);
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
                break;
            default:
                break;
        }
        logger.info("RobotChatbotSseChatModelParamBuild_171Vega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }







}
