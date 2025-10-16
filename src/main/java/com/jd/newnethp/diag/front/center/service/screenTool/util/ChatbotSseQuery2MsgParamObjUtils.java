package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.tp.common.utils.Objects;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName ChatbotSseQuery2MsgParamObjUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 18:16 2025/6/24
 **/
@Slf4j
public class ChatbotSseQuery2MsgParamObjUtils {


    public static ChatMessageDTO  query2ChatMessageObj(ChatbotStreamRequestParam param){
        if (Objects.isNull(param)){
            return null;
        }
        ChatbotStreamQueryParam query = param.getQuery();
        if (Objects.isNull(query)){
            return null;
        }
        // 处理切换档案时候的query
        JSONObject customBizJsonObj = RobotMsgParseUtil.parseQueryCustomBizObj(param);
        boolean isHealthyRecordPatientSelectBizCode = false;
        if (Objects.nonNull(customBizJsonObj)){
            isHealthyRecordPatientSelectBizCode = customBizJsonObj.containsKey("patientId");
        }
        ChatMessageDTO messageDTO =new ChatMessageDTO();
        messageDTO.setRole("user");
        String type = query.getType();
        if (Objects.equals(type,"text")){
            messageDTO.setContent(query.getContent());
            if (isHealthyRecordPatientSelectBizCode){
                String msgText = customBizJsonObj.getString("lastQuery");
                if (StringUtil.isNotBlank(msgText)){
                    messageDTO.setContent(msgText);
                }
            }
        }else if (Objects.equals(type,"image")){
            String imgUrl = query.getUrl();
            if (StringUtil.isNotBlank(imgUrl)) {
                List<Map> msgList = new ArrayList<>();
                List<String> separationImgList = separationImg(imgUrl);
                for (String url : separationImgList) {
                    Map imgMsg = new HashMap();
                    imgMsg.put("type", "image_url");
                    Map urlMap = new HashMap();
                    urlMap.put("url", url);
                    imgMsg.put("image_url", urlMap);
                    msgList.add(imgMsg);
                }
                messageDTO.setContent(msgList);
            }
        }else if (Objects.equals(type,"template2")) {
            final String content = query.getContent();
            final JSONObject jsonObject = JSON.parseObject(content);
            final String text = jsonObject.getString("text");
            final String imgUrl1 = jsonObject.getString("imgUrl");
            if (StringUtil.isBlank(imgUrl1)) {
                messageDTO.setContent(text);
            } else {
                List<Map> msgList = new ArrayList<>();
                Map txtMsg = new HashMap();
                txtMsg.put("type", "text");
                txtMsg.put("text", text);
                msgList.add(txtMsg);
                List<String> separationImgList = separationImg(imgUrl1);
                for (String url : separationImgList) {
                    Map imgMsg = new HashMap();
                    imgMsg.put("type", "image_url");
                    Map urlMap = new HashMap();
                    urlMap.put("url", url);
                    imgMsg.put("image_url", urlMap);
                    msgList.add(imgMsg);
                }
                messageDTO.setContent(msgList);
            }
        }
        log.info("ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj -> getMessage:{}", JSON.toJSONString(messageDTO));
        return messageDTO;


    }

    /**
     * 构建模型回复消息
     * @param llmResult
     * @return
     */
    public static ChatMessageDTO   buildAssistantChatMessageObj(String llmResult){
        ChatMessageDTO messageDTO =new ChatMessageDTO();
        messageDTO.setRole("assistant");
        messageDTO.setContent(llmResult);
        return messageDTO;
    }



    private static List<String>   separationImg(String imgUrl){
        List<String> itemsList = Arrays.stream(imgUrl.split(","))
                .collect(Collectors.toList());
        return itemsList;
    }



    public static String   getTextQuery(ChatbotStreamRequestParam param){
        if (Objects.isNull(param)){
            return null;
        }
        ChatbotStreamQueryParam query = param.getQuery();
        if (Objects.isNull(query)){
            return null;
        }
        String type = query.getType();
        String content = null;
        if (Objects.equals(type,"text")){
            content = query.getContent();
        }else if (Objects.equals(type,"template2")) {
            content = query.getContent();
        }
        log.info("ChatbotSseQuery2MsgParamObjUtils.getTextQuery -> content:{}", content);
        return content;
    }



}
