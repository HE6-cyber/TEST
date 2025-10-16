package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName ChatbotSseQuery2MsgObjUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 18:38 2025/7/14
 **/
@Slf4j
public class ChatbotSseQuery2MsgObjUtils {

    public static Map<String,Object>  query2ChatMessageObj(ChatbotStreamQueryParam query){
        if (Objects.isNull(query)){
            return null;
        }
        Map<String,Object> messageDTO =new HashMap<>();
        messageDTO.put("role","user");
        String type = query.getType();
        switch (type) {
            case "text":
                messageDTO.put("content",query.getContent());
                break;
            case "image":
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
                    messageDTO.put("content",msgList);
                }
                break;
            case "template2":
                final String content = query.getContent();
                final JSONObject jsonObject = JSON.parseObject(content);
                final String text = jsonObject.getString("text");
                final String imgUrl1 = jsonObject.getString("imgUrl");
                if (StringUtil.isBlank(imgUrl1)) {
                    messageDTO.put("content",text);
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
                    messageDTO.put("content",msgList);
                }
            default:
                break;
        }
        log.info("ChatbotSseQuery2MsgObjUtils.query2ChatMessageObj -> getMessage:{}", JSON.toJSONString(messageDTO));
        return messageDTO;


    }


    private static List<String>   separationImg(String imgUrl){
        List<String> itemsList = Arrays.stream(imgUrl.split(","))
                .collect(Collectors.toList());
        return itemsList;
    }
}
